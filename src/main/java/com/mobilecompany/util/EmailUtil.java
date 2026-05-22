package com.mobilecompany.util;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmailUtil {
    private static final Logger logger = LoggerFactory.getLogger(EmailUtil.class);

    private static final String HOST = "smtp.gmail.com";
    private static final String FROM = "nadia2411122000@gmail.com";
    private static final String TO = "nadia2411122000@gmail.com";

    public static void sendCriticalError(String errorDetails) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("nadia2411122000@gmail.com", "yisv auam pfbh zxta");
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("nadia2411122000@gmail.com"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse("nadia2411122000@gmail.com"));
            message.setSubject("MobileCompany: Critical Error");
            message.setText("Помилка бази даних: " + errorDetails);

            logger.info("Відправка листа через SMTP...");
            Transport.send(message);
            logger.info("ЛИСТ УСПІШНО ВІДПРАВЛЕНО!");

        } catch (MessagingException e) {
            logger.error("ПОМИЛКА ВІДПРАВКИ: {}", e.getMessage());
            e.printStackTrace();
        }
    }
}