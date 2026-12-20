# Retrospectiva — migração para Hexagonal (T1)

> Rascunho para o estudante editar. Baseado em `git log` (commit
> `refactor: T1-16 migra Product e ProductSku para arquitetura hexagonal`),
> em `specs/hexagonal-archunit/` e em `docs/adr/0001-arquitetura-hexagonal.md`.
> Troque pelos fatos que você de fato viveu.

## Resultado

```
 Antes                          Depois
 -----                          ------
 entity/ useCase/ adapters/     domain/ application/ adapters/ config/
 useCase -> DataMapper (dívida) application sem adapters (ArchUnit)
 violações congeladas           ArchUnit sem freeze, no verify e no CI
```

Fluxo final: Controller -> port.in -> Service -> port.out ->
PersistenceAdapter -> JPA -> Presenter -> ResponseEntity.

## 5 dificuldades

1. **Gateways e interactors importavam `DataMapper` (JPA).** Trocar o tipo no
   contrato do gateway obrigava a mexer em adapter, service e testes ao mesmo
   tempo; não dava para migrar em passos minúsculos.
2. **Regras ArchUnit antes do código migrado.** Escrever a regra estrita
   primeiro gerava dezenas de falhas; o freeze resolveu, mas foi preciso
   disciplina para que ele só diminuísse.
3. **Onde ficam as exceções.** `domain.exception` x `application.exception`: o
   domínio não pode importar a camada de aplicação, então tive de separar as
   exceções e ajustar o `GlobalExceptionHandler`.
4. **Presenter como porta de saída.** Entender que o presenter é uma porta de
   `application.port.out` implementada em `adapters.in.web` foi
   contraintuitivo (um adapter de entrada implementando porta de saída).
5. **Coexistência dos dois layouts.** Durante a migração `entity`/`useCase` e
   `domain`/`application` conviviam; era fácil importar o pacote errado e a
   documentação ficava dizendo uma coisa e o código outra.

## 3 decisões que eu mudaria

1. **Começar pelo ArchUnit com regras estritas por pacote migrado**, em vez de
   regras legadas + freeze: menos estado intermediário e nenhum arquivo de
   violações para manter.
2. **Mover as exceções para `application.exception` desde a T1-01**, junto
   com a decisão de nomes (`*UseCase`, `*PersistenceAdapter`, `*JpaEntity`),
   para não renomear de novo a cada fatia.
3. **Atualizar a documentação (`AGENTS.md`, agentes) a cada bloco**, não só na
   T1-20: durante semanas os agentes orientaram com o fluxo antigo.

## Para revisar com o mentor

- Um desenvolvedor novo cria a feature "Coupon" lendo só o `AGENTS.md`?
- Alguma dificuldade acima não foi real? Troque por uma que foi.
