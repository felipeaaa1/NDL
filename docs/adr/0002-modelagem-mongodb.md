# ADR 0002 — Modelagem MongoDB (embed x reference)

**Status:** T2-03 finalizada: padrões de acesso, Brand, Category, Product/SKU,
snapshots e diagramas foram decididos. As frequências continuam sendo hipóteses.

## Contexto

A trilha `specs/mongodb-saida/` adiciona o Mongo como segundo adapter de saída,
escolhido por `app.persistence.provider`. Em Mongo a modelagem parte dos
**padrões de acesso**, não das tabelas: o que é lido junto deve, quando
fizer sentido, ficar no mesmo documento. Hoje o modelo é relacional (JPA,
migrations Flyway) e as consultas abaixo mostram o que o modelo novo precisa
atender.

## Padrões de acesso

A coluna "frequência" é **hipótese**: não há métricas nem logs no repositório.

| Consulta | Filtros | Ordenação | Campos | Paginação | Frequência (hipótese) | Origem no código |
|----------|---------|-----------|--------|-----------|-----------------------|------------------|
| Listagem pública de SKUs | `product.active` e `sku.active` = true; `name` e `description` do Product (contém, sem caixa); `brandId` e `categoryId` opcionais | `sku.createdAt ASC, sku.id DESC` | skuId, productId, product.name, price, stock, createdAt | Cursor (`createdAt` + `skuId`), `Slice` | Muito alta (vitrine) | `ProductSkuJpaRepository.findPublicSkus` (INNER JOIN Product) |
| Listagem de Products | `active` = true; `name`/`description` contém; `brandId`, `categoryId` opcionais | Nenhuma explícita (sem `ORDER BY`) | Entidade Product inteira | Offset (`Pageable`), `Slice` | Média (administração) | `ProductJpaRepository.findProducts` |
| Busca de Brand por nome | Query by Example: `name` contém, sem caixa; `active` = true (valor padrão do construtor entra no exemplo) | `name ASC, id ASC` | id, name, createdAt | Offset (`PageRequest`), `Page` com total | Baixa (cadastro auxiliar) | `BrandPersistenceAdapter.list` |
| Listagem de Category | Query by Example: `name` contém; `parentId` igual; `active` = true | Nenhuma | id, name, parentId, createdAt | Offset (`PageRequest.of(page, size)`), sem validar/limitar `size` | Média (menus/filtros) | `CategoryPersistenceAdapter.list` |

### Respostas às perguntas da issue

- **Quem lê mais: listagem de SKU ou edição de Product?** Hipótese: a listagem
  pública de SKU, por ser a vitrine, enquanto Product é editado por
  administradores. Isso favorece uma leitura barata de SKU, com os campos de
  Product necessários no snapshot do SKU.
- **Se Brand é renomeada, quantos documentos mudam?** No relacional, um só: a
  listagem de SKU não traz o nome da Brand (só filtra por `brandId`). No
  Mongo, apenas a Brand muda: os SKUs não duplicam seu nome.
- **Quais invariantes precisam de atomicidade?** Pelo código atual: unicidade
  de nome entre ativos (`existsByNameAndActiveTrue`, em Brand e Category) e
  existência do `parentId` (`existsById`). Ambas são checadas antes de salvar,
  sem transação que as proteja. Cabem em um documento só a mudança de um
  agregado; a unicidade exigirá índice único no Mongo (a detalhar).

### Observações sobre o estado atual

- **Não existe árvore de Category hoje:** a listagem é plana e só devolve
  `parentId`; ninguém monta hierarquia nem navega por descendentes.
- Category não tem ordenação nem limite máximo de `size` na listagem.
- **Corrigido:** `CategoryPersistenceAdapter.getById`, `update` e `delete`
  usavam `findById` sem filtrar `active` (Category inativa podia ser lida,
  alterada e "excluída" de novo). Agora usam `findByIdAndActiveTrue`, como
  Brand; inativa = "não encontrada" (mesmo contrato: `Optional.empty`, `null`
  no update, no-op no delete; o use case responde `NotFound`).
- **Brand, tamanho do nome (resolvido sem código):** o domínio aceita 3 a 50
  caracteres (`CommonBrand.nameIsValid`) e a coluna `varchar(150)` é apenas um
  limite maior. O domínio é a fonte da verdade, toda escrita passa por ele
  (`BrandRegisterInteractor` valida antes de salvar), então nenhum valor
  entre 51 e 150 chega ao banco. Alinhar a coluna exigiria nova migration, sem
  ganho real; **no Mongo, a regra vale 3–50** (e, se houver validador
  `$jsonSchema`, `minLength: 3`, `maxLength: 50`).
- Nota fora de escopo: `CommonCategory.nameIsValid` usa `< 50` (máx. 49) e
  Brand usa `<= 50`; pequena inconsistência entre as duas regras.

## Decisão: Brand

**Guardar em Brand apenas o UUID de `createdBy` (e `updatedBy`), sem snapshot do
usuário.**

Justificativa, a partir do código:

- Nenhum consumidor usa dados do usuário criador. `BrandGatewayResponseDTO`
  carrega `id`, `name`, `createdAt`; `BrandResponseDTO` e o
  `BrandResponseFormatter` expõem o mesmo; `createdBy`/`updatedBy` só são
  gravados em `BrandJpaEntity` (via `CurrentUserProvider`) e ignorados na
  busca (`withIgnorePaths`). O domínio (`CommonBrand`) nem os conhece.
- Os padrões de acesso de Brand (busca por nome) não leem o criador; duplicar
  nome/login do usuário seria custo de atualização sem leitura que o use.
- O id basta para auditoria e permite buscar o usuário depois, se surgir
  necessidade.

Documento proposto (apenas proposta; nada implementado):

- Collection: `brand` (**singular**, seguindo a convenção do projeto: tabelas
  `brand`, `category`, `product`, `product_sku`, `app_user`, `customer` nas
  migrations V1/V5; entidades `BrandJpaEntity` etc. com `@Table(name = "brand")`;
  pacotes `brand`, `category`, `product`). Conceitualmente o nome em inglês
  está correto; só o plural não. O plural é convenção comum de Mongo, mas aqui
  vale a coerência entre os dois providers.
- `_id`: UUID (mantém o id atual e a compatibilidade com referências em
  Product).
- Campos: `name` (string), `active` (boolean, padrão `true`).
- Auditoria: `createdBy` (UUID), `createdAt`, `updatedBy` (UUID), `updatedAt`.
  No JPA, `@CreationTimestamp`/`@UpdateTimestamp` preenchem as datas; no Mongo
  isso precisa de equivalente (ex.: auditing do Spring Data), a decidir na
  implementação.
- Busca por nome e unicidade: ver decisões abaixo.

```text
brand
{
  _id:       UUID,
  name:      "Nike",
  active:    true,
  createdBy: UUID,
  createdAt: ISODate,
  updatedBy: UUID | null,
  updatedAt: ISODate
}
```

### Decisão: busca por nome ("contém")

**Decisão: regex escapado, sem âncora e case-insensitive, com varredura da
collection (sem índice dedicado de busca).** Isso mantém a semântica atual
(`StringMatcher.CONTAINING` + `withIgnoreCase`), preservando o comportamento
entre providers.

Opções avaliadas:

| Opção | "Contém"? | Índice ajuda? | Custo/Observação |
|-------|-----------|---------------|------------------|
| Regex `/texto/i` (varredura) | Sim, igual ao atual | Não (lê todos os docs) | Zero infra; ok enquanto a collection for pequena (centenas/milhares de marcas) |
| Índice `text` | **Não**: casa por palavra inteira/radical (stemming), não por trecho ("ik" não acha "Nike") | Sim | Muda a semântica; uma só por collection |
| Atlas Search (Lucene) | Sim, com `wildcard`/`nGram` | Sim | Só no Atlas, exige índice de busca e outra API (`$search`); M0 tem limite de índices de search e o teste local (Mongo comum) não o suporta |
| Prefixo `^texto` + índice (collation `strength: 2`) | **Não** (só "começa com") | Sim | Rápido, mas muda a semântica |

Por quê: Brand é cadastro auxiliar de baixa frequência (hipótese) e pequeno;
varrer poucos documentos custa milissegundos. Índice text/prefixo trocaria a
regra de negócio por desempenho que ninguém precisa hoje; Atlas Search amarra
o código ao Atlas, quebrando a troca de provider e os testes locais.

Cuidados: o texto do usuário deve ser escapado (`Pattern.quote`) para não virar
regex arbitrária (injeção/ReDoS). Ordenação `name ASC, id ASC` continua; um
índice simples em `name` ajuda a ordenar, não a filtrar.

Gatilho para revisar: se Brand/Product passarem de ~dezenas de milhares de
documentos ou a busca virar lenta, avaliar Atlas Search (`nGram`) só para a
listagem de Product, que é a consulta mais quente.

### Decisão: unicidade de nome

Evidência no código atual:

- `brand`: `name VARCHAR(150) NOT NULL UNIQUE`
  (`V5__DDL_create_brand_and_category_table.sql`, linha 9). Unicidade
  **global**, inclusive inativos.
- `category`: **sem** UNIQUE no nome (V5, linhas 18-27).
- `product`: **sem** UNIQUE no nome (V1, linha 58; V4 só acrescenta colunas).
  (Só `product_sku.sku_code` é UNIQUE, V11 linha 19.)
- Use cases: `BrandRegisterInteractor` linhas 36 (create) e 84 (update);
  `CategoryRegisterInteractor` linhas 40 e 91;
  `ProductRegisterInteractor` linhas 90 e 161. Todas consultam
  *entre ativos* (`existsByNameAndActiveTrue` / `...IdNotAndActiveTrue`).
  Em `BrandJpaRepository` linhas 10-12; `JpaCategoryRepository` linhas 8-10.

Consequências (achado): a regra do use case é "único entre ativos", mas em
Brand o banco é mais rígido. Se uma Brand for desativada e outra ativa com o
mesmo nome for criada, o use case deixa passar e o Postgres rejeita
(violação de UNIQUE, resultaria em erro 500). Category e Product dependem só da
checagem prévia, que tem condição de corrida (dois requests simultâneos).

**Decisão para o Mongo:** índice único **parcial**, `{ name: 1 }` com
`unique: true`, `partialFilterExpression: { active: true }` e collation
`strength: 2` (sem diferenciar caixa), em `brand` e `category` (e, se o
estudante confirmar, `product`). A regra do use case continua como validação
amigável (devolve `ExistByName`); o índice é a rede de segurança contra a
corrida, e alinha o banco à regra real (inativos podem repetir nome). O
adapter deve traduzir `DuplicateKeyException` para o mesmo resultado de
"já existe".

Proposta (não criada) para o Postgres, para igualar o comportamento: nova
migration `V13__...` que remova o `UNIQUE` de `brand.name` e crie
`CREATE UNIQUE INDEX ... ON ecommerce.brand (lower(name)) WHERE active`
(idem category, se desejado). Depende de decisão do estudante.

### Consequências e trade-offs

- Documento pequeno, sem embed nem duplicação: nada para sincronizar quando um
  usuário muda.
- Mostrar "criado por <nome>" no futuro exigirá uma segunda consulta (ou
  mudar a decisão); aceitável porque hoje ninguém precisa disso.
- Não há integridade referencial: o Mongo não garante que `createdBy` exista.
- A busca "contém" faz varredura (aceito pelo volume); paginação offset com
  `skip` degrada em volumes grandes (baixo risco para Brand).
- O índice único parcial exige criar o índice na inicialização/migração do
  Mongo; sem ele a unicidade fica só na checagem do use case.
- Soft delete (`active`) é mantido para preservar o comportamento atual.

## Decisão: Category

Usar `parentId` como referência à Category pai, ou `null` para uma raiz. Não
usar `ancestors` nem `path` agora: o código atual só faz listagem plana por
pai, sem consulta de descendentes. Essas alternativas facilitariam percorrer a
hierarquia, mas duplicariam dados e exigiriam atualizações ao mover uma
categoria, sem atender a uma consulta atual.

## Decisão: Product e SKU

`product` e `product_sku` são collections próprias, sem embed de SKUs no
Product; cada SKU referencia seu Product por `productId`. O SKU mantém
`active`, `skuCode` com unicidade global, `attributes`, `price`, `stock`,
`createdAt` e `updatedAt`, além da referência e da auditoria.

O snapshot no SKU copia somente `name`, `description`, `brandId`,
`categoryId` e `productActive` do Product (`productActive` corresponde a
`active` no Product). Não copia o nome da Brand nem o da Category.

### Estratégia de atualização do snapshot

- Criar um SKU captura o snapshot atual do Product.
- Ao atualizar um Product, sincronizar todos os campos copiados nos SKUs que
  referenciam seu `productId` com `updateMany`. Desativar ou reativar Product
  também atualiza `productActive` nos SKUs.
- A sincronização pode ser síncrona, mas uma falha pode deixar a atualização
  parcial. É necessário prever retry e reconciliação com o estado atual do
  Product, inclusive para SKUs criados durante a atualização.
- Renomear Brand não atualiza SKUs: eles não duplicam o nome da Brand.

### Consequências e trade-offs

Collections próprias evitam que o crescimento dos SKUs faça o documento do
Product atingir o limite de 16 MB e permitem paginação por cursor diretamente
por SKU. Em troca, o snapshot exige sincronização e pode haver inconsistência
temporária entre Product e SKU, mesmo quando a atualização é síncrona.
`updateMany` não é uma transação multi-documento: cada alteração de documento
é atômica individualmente, mas o conjunto não é atômico.

## Diagramas dos documentos

Exemplos de documentos propostos, ainda não implementados:

### brand

```text
brand
{
  _id:       UUID,
  name:      "Nike",
  active:    true,
  createdBy: UUID,
  createdAt: ISODate,
  updatedBy: UUID | null,
  updatedAt: ISODate
}
```

### category

```text
category
{
  _id:       UUID,
  name:      "Shoes",
  parentId:  UUID | null,
  active:    true,
  createdBy: UUID,
  createdAt: ISODate,
  updatedBy: UUID | null,
  updatedAt: ISODate
}
```

### product

```text
product
{
  _id:         UUID,
  name:        "Running shoe",
  description: "Lightweight shoe",
  brandId:     UUID,
  categoryId:  UUID,
  active:      true,
  createdBy:   UUID,
  createdAt:   ISODate,
  updatedBy:   UUID | null,
  updatedAt:   ISODate
}
```

### product_sku

```text
product_sku
{
  _id:           UUID,
  productId:     UUID,
  skuCode:       "SHOE-42",
  attributes:    { size: "42" },
  price:         Decimal128("199.90"),
  stock:         10,
  active:        true,
  name:          "Running shoe",
  description:   "Lightweight shoe",
  brandId:       UUID,
  categoryId:    UUID,
  productActive: true,
  createdBy:     UUID,
  createdAt:     ISODate,
  updatedBy:     UUID | null,
  updatedAt:     ISODate
}
```

## Questões em aberto

- Como alinhar a unicidade de Product no Mongo ao comportamento do JPA:
  também usar índice parcial?
- Criar migration no PostgreSQL para alinhar a regra de unicidade?
- Frequência das consultas é hipótese (indiferente para o estudante).
