package com.zapasok.mail;

public interface MailClient {

	void sendPasswordRecoveryEmail(String toEmail, String displayName, String resetLink);

}
