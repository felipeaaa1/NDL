package com.ndlcommerce.application.port.out;

import java.io.IOException;
import java.util.UUID;

public interface EmailSender {

  void sendValidationEmail(String recipient, String subject, UUID token) throws IOException;
}
