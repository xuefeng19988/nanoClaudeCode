package webber.vsb.agent.tools;

import webber.vsb.agent.email.EmailAccount;
import webber.vsb.agent.email.EmailAccountStore;

import javax.mail.Address;
import javax.mail.BodyPart;
import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Store;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeUtility;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class EmailTool implements Tool {
    private final EmailAccountStore store = new EmailAccountStore();

    @Override
    public String getName() {
        return "email";
    }

    @Override
    public String getDescription() {
        return "Send and read email using configured accounts.";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "object");
        Map<String, Object> properties = new HashMap<String, Object>();
        properties.put("action", createStringSchema("Action: list, read, send"));
        properties.put("account", createStringSchema("Account key"));
        properties.put("folder", createStringSchema("Mail folder name"));
        properties.put("limit", createIntegerSchema("Max messages to list"));
        properties.put("messageId", createIntegerSchema("Message number to read"));
        properties.put("to", createStringSchema("Recipients, comma separated"));
        properties.put("subject", createStringSchema("Email subject"));
        properties.put("body", createStringSchema("Email body"));
        schema.put("properties", properties);
        List<String> required = new ArrayList<String>();
        required.add("action");
        schema.put("required", required);
        return schema;
    }

    private Map<String, Object> createStringSchema(String description) {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "string");
        schema.put("description", description);
        return schema;
    }

    private Map<String, Object> createIntegerSchema(String description) {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "integer");
        schema.put("description", description);
        return schema;
    }

    @Override
    public String execute(Map<String, Object> input) {
        String action = getString(input, "action");
        if (action == null || action.trim().isEmpty()) {
            return "Error: action is required";
        }
        EmailAccount account = resolveAccount(getString(input, "account"));
        if (account == null || !account.isEnabled()) {
            return "Error: email account not found or disabled";
        }
        try {
            if ("list".equalsIgnoreCase(action)) {
                return listMessages(account, input);
            }
            if ("read".equalsIgnoreCase(action)) {
                return readMessage(account, input);
            }
            if ("send".equalsIgnoreCase(action)) {
                return sendMessage(account, input);
            }
            return "Error: unsupported action " + action;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private EmailAccount resolveAccount(String key) {
        Map<String, EmailAccount> accounts = store.load();
        if (key != null && accounts.containsKey(key)) {
            return accounts.get(key);
        }
        for (EmailAccount account : accounts.values()) {
            if (account != null && account.isEnabled()) {
                return account;
            }
        }
        return null;
    }

    private String listMessages(EmailAccount account, Map<String, Object> input) throws Exception {
        Folder folder = null;
        Store mailStore = null;
        try {
            Session session = Session.getInstance(buildImapProps(account));
            mailStore = session.getStore(account.isImapSsl() ? "imaps" : "imap");
            mailStore.connect(account.getImapHost(), account.getImapPort(), account.getUsername(), account.getPassword());
            String folderName = getString(input, "folder");
            if (folderName == null || folderName.trim().isEmpty()) {
                folderName = "INBOX";
            }
            folder = mailStore.getFolder(folderName);
            folder.open(Folder.READ_ONLY);
            int limit = getInt(input, "limit", 10);
            int total = folder.getMessageCount();
            int start = Math.max(1, total - limit + 1);
            List<String> lines = new ArrayList<String>();
            for (int i = start; i <= total; i++) {
                Message msg = folder.getMessage(i);
                String subject = decodeText(msg.getSubject());
                String from = addressesToString(msg.getFrom());
                String date = msg.getReceivedDate() != null ? msg.getReceivedDate().toString() : "";
                lines.add(i + " | " + date + " | " + from + " | " + subject);
            }
            return joinLines(lines);
        } finally {
            if (folder != null && folder.isOpen()) {
                folder.close(false);
            }
            if (mailStore != null) {
                mailStore.close();
            }
        }
    }

    private String readMessage(EmailAccount account, Map<String, Object> input) throws Exception {
        Folder folder = null;
        Store mailStore = null;
        try {
            Session session = Session.getInstance(buildImapProps(account));
            mailStore = session.getStore(account.isImapSsl() ? "imaps" : "imap");
            mailStore.connect(account.getImapHost(), account.getImapPort(), account.getUsername(), account.getPassword());
            String folderName = getString(input, "folder");
            if (folderName == null || folderName.trim().isEmpty()) {
                folderName = "INBOX";
            }
            folder = mailStore.getFolder(folderName);
            folder.open(Folder.READ_ONLY);
            int messageId = getInt(input, "messageId", -1);
            if (messageId <= 0) {
                return "Error: messageId is required";
            }
            Message msg = folder.getMessage(messageId);
            StringBuilder sb = new StringBuilder();
            sb.append("Subject: ").append(decodeText(msg.getSubject())).append("\n");
            sb.append("From: ").append(addressesToString(msg.getFrom())).append("\n");
            sb.append("To: ").append(addressesToString(msg.getRecipients(Message.RecipientType.TO))).append("\n");
            if (msg.getReceivedDate() != null) {
                sb.append("Date: ").append(msg.getReceivedDate().toString()).append("\n");
            }
            sb.append("\n");
            sb.append(extractText(msg));
            return sb.toString();
        } finally {
            if (folder != null && folder.isOpen()) {
                folder.close(false);
            }
            if (mailStore != null) {
                mailStore.close();
            }
        }
    }

    private String sendMessage(EmailAccount account, Map<String, Object> input) throws Exception {
        String to = getString(input, "to");
        String subject = getString(input, "subject");
        String body = getString(input, "body");
        if (to == null || to.trim().isEmpty()) {
            return "Error: to is required";
        }
        Properties props = buildSmtpProps(account);
        Session session = Session.getInstance(props);
        MimeMessage message = new MimeMessage(session);
        String from = account.getEmail();
        if (from == null || from.trim().isEmpty()) {
            from = account.getUsername();
        }
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        if (subject != null) {
            message.setSubject(subject, "UTF-8");
        }
        if (body != null) {
            message.setText(body, "UTF-8");
        }
        Transport transport = session.getTransport(account.isSmtpSsl() ? "smtps" : "smtp");
        try {
            transport.connect(account.getSmtpHost(), account.getSmtpPort(), account.getUsername(), account.getPassword());
            transport.sendMessage(message, message.getAllRecipients());
        } finally {
            transport.close();
        }
        return "Email sent.";
    }

    private Properties buildImapProps(EmailAccount account) {
        Properties props = new Properties();
        props.put("mail.store.protocol", account.isImapSsl() ? "imaps" : "imap");
        props.put("mail.imap.ssl.enable", String.valueOf(account.isImapSsl()));
        props.put("mail.imaps.ssl.enable", String.valueOf(account.isImapSsl()));
        return props;
    }

    private Properties buildSmtpProps(EmailAccount account) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", account.getSmtpHost());
        props.put("mail.smtp.port", String.valueOf(account.getSmtpPort()));
        props.put("mail.smtp.ssl.enable", String.valueOf(account.isSmtpSsl()));
        props.put("mail.smtp.starttls.enable", String.valueOf(account.isSmtpStartTls()));
        props.put("mail.smtp.starttls.required", String.valueOf(account.isSmtpStartTls()));
        return props;
    }

    private String getString(Map<String, Object> input, String key) {
        Object value = input.get(key);
        return value == null ? null : value.toString();
    }

    private int getInt(Map<String, Object> input, String key, int defaultValue) {
        Object value = input.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(value.toString());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private String decodeText(String value) {
        if (value == null) {
            return "";
        }
        try {
            return MimeUtility.decodeText(value);
        } catch (Exception e) {
            return value;
        }
    }

    private String addressesToString(Address[] addresses) {
        if (addresses == null || addresses.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < addresses.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(addresses[i].toString());
        }
        return sb.toString();
    }

    private String extractText(Object part) throws Exception {
        if (part == null) {
            return "";
        }
        if (part instanceof Message) {
            return extractText(((Message) part).getContent());
        }
        if (part instanceof Multipart) {
            Multipart multipart = (Multipart) part;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);
                String text = extractText(bodyPart);
                if (text != null && !text.trim().isEmpty()) {
                    sb.append(text).append("\n");
                }
            }
            return sb.toString().trim();
        }
        if (part instanceof BodyPart) {
            BodyPart bodyPart = (BodyPart) part;
            if (bodyPart.isMimeType("text/plain")) {
                Object content = bodyPart.getContent();
                return content != null ? content.toString() : "";
            }
            if (bodyPart.isMimeType("text/html")) {
                Object content = bodyPart.getContent();
                return content != null ? content.toString() : "";
            }
            return extractText(bodyPart.getContent());
        }
        return part.toString();
    }

    private String joinLines(List<String> lines) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(lines.get(i));
        }
        return sb.toString();
    }
}
