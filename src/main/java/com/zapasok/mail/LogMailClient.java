package com.zapasok.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class LogMailClient implements MailClient {

	private static final Logger log = LoggerFactory.getLogger(LogMailClient.class);

	@Override
	public void sendPasswordRecoveryEmail(String toEmail, String displayName, String resetLink) {
		log.info("[LOCAL MAIL STUB] Password recovery email prepared for recipient='{}' (link omitted from logs for security)",
				displayName);
	}

}
