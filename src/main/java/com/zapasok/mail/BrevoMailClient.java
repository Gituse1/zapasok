package com.zapasok.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class BrevoMailClient implements MailClient {

	private static final Logger log = LoggerFactory.getLogger(BrevoMailClient.class);

	@Override
	public void sendPasswordRecoveryEmail(String toEmail, String displayName, String resetLink) {
		// TODO: Підключити виклик Brevo HTTPS API (POST https://api.brevo.com/v3/smtp/email)
		log.info("[BREVO STUB] Dispatching recovery email via Brevo API");
	}

}
