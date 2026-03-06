package webber.vsb.agent.email;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import webber.vsb.agent.config.Config;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmailAccountStore {
    private final ObjectMapper mapper = new ObjectMapper();
    private final File storeFile;

    public EmailAccountStore() {
        String workDir = Config.getInstance().getWorkDir();
        File codeDir = new File(workDir, "code");
        if (!codeDir.exists()) {
            codeDir.mkdirs();
        }
        File targetFile = new File(codeDir, "email_accounts.json");
        File legacyFile = new File(workDir, "email_accounts.json");
        if (!targetFile.exists() && legacyFile.exists()) {
            legacyFile.renameTo(targetFile);
        }
        this.storeFile = targetFile;
        ensureDefaults();
    }

    public synchronized Map<String, EmailAccount> load() {
        if (!storeFile.exists()) {
            return new HashMap<String, EmailAccount>();
        }
        try {
            List<EmailAccount> accounts = mapper.readValue(storeFile, new TypeReference<List<EmailAccount>>() {});
            Map<String, EmailAccount> mapped = new HashMap<String, EmailAccount>();
            if (accounts != null) {
                for (EmailAccount account : accounts) {
                    if (account != null && account.getKey() != null) {
                        mapped.put(account.getKey(), account);
                    }
                }
            }
            return mapped;
        } catch (IOException e) {
            return new HashMap<String, EmailAccount>();
        }
    }

    private void ensureDefaults() {
        if (storeFile.exists()) {
            return;
        }
        List<EmailAccount> defaults = new ArrayList<EmailAccount>();
        EmailAccount qq = new EmailAccount();
        qq.setKey("qq");
        qq.setEmail("");
        qq.setUsername("");
        qq.setPassword("");
        qq.setImapHost("imap.qq.com");
        qq.setImapPort(993);
        qq.setImapSsl(true);
        qq.setSmtpHost("smtp.qq.com");
        qq.setSmtpPort(465);
        qq.setSmtpSsl(true);
        qq.setSmtpStartTls(false);
        qq.setEnabled(false);
        defaults.add(qq);

        EmailAccount foxmail = new EmailAccount();
        foxmail.setKey("foxmail");
        foxmail.setEmail("");
        foxmail.setUsername("");
        foxmail.setPassword("");
        foxmail.setImapHost("imap.foxmail.com");
        foxmail.setImapPort(993);
        foxmail.setImapSsl(true);
        foxmail.setSmtpHost("smtp.foxmail.com");
        foxmail.setSmtpPort(465);
        foxmail.setSmtpSsl(true);
        foxmail.setSmtpStartTls(false);
        foxmail.setEnabled(false);
        defaults.add(foxmail);

        EmailAccount mail163 = new EmailAccount();
        mail163.setKey("163");
        mail163.setEmail("");
        mail163.setUsername("");
        mail163.setPassword("");
        mail163.setImapHost("imap.163.com");
        mail163.setImapPort(993);
        mail163.setImapSsl(true);
        mail163.setSmtpHost("smtp.163.com");
        mail163.setSmtpPort(465);
        mail163.setSmtpSsl(true);
        mail163.setSmtpStartTls(false);
        mail163.setEnabled(false);
        defaults.add(mail163);

        EmailAccount mail126 = new EmailAccount();
        mail126.setKey("126");
        mail126.setEmail("");
        mail126.setUsername("");
        mail126.setPassword("");
        mail126.setImapHost("imap.126.com");
        mail126.setImapPort(993);
        mail126.setImapSsl(true);
        mail126.setSmtpHost("smtp.126.com");
        mail126.setSmtpPort(465);
        mail126.setSmtpSsl(true);
        mail126.setSmtpStartTls(false);
        mail126.setEnabled(false);
        defaults.add(mail126);

        EmailAccount yeah = new EmailAccount();
        yeah.setKey("yeah");
        yeah.setEmail("");
        yeah.setUsername("");
        yeah.setPassword("");
        yeah.setImapHost("imap.yeah.net");
        yeah.setImapPort(993);
        yeah.setImapSsl(true);
        yeah.setSmtpHost("smtp.yeah.net");
        yeah.setSmtpPort(465);
        yeah.setSmtpSsl(true);
        yeah.setSmtpStartTls(false);
        yeah.setEnabled(false);
        defaults.add(yeah);

        EmailAccount sina = new EmailAccount();
        sina.setKey("sina");
        sina.setEmail("");
        sina.setUsername("");
        sina.setPassword("");
        sina.setImapHost("imap.sina.com");
        sina.setImapPort(993);
        sina.setImapSsl(true);
        sina.setSmtpHost("smtp.sina.com");
        sina.setSmtpPort(465);
        sina.setSmtpSsl(true);
        sina.setSmtpStartTls(false);
        sina.setEnabled(false);
        defaults.add(sina);

        EmailAccount sohu = new EmailAccount();
        sohu.setKey("sohu");
        sohu.setEmail("");
        sohu.setUsername("");
        sohu.setPassword("");
        sohu.setImapHost("imap.sohu.com");
        sohu.setImapPort(993);
        sohu.setImapSsl(true);
        sohu.setSmtpHost("smtp.sohu.com");
        sohu.setSmtpPort(465);
        sohu.setSmtpSsl(true);
        sohu.setSmtpStartTls(false);
        sohu.setEnabled(false);
        defaults.add(sohu);

        EmailAccount mail139 = new EmailAccount();
        mail139.setKey("139");
        mail139.setEmail("");
        mail139.setUsername("");
        mail139.setPassword("");
        mail139.setImapHost("imap.139.com");
        mail139.setImapPort(993);
        mail139.setImapSsl(true);
        mail139.setSmtpHost("smtp.139.com");
        mail139.setSmtpPort(465);
        mail139.setSmtpSsl(true);
        mail139.setSmtpStartTls(false);
        mail139.setEnabled(false);
        defaults.add(mail139);

        EmailAccount aliyun = new EmailAccount();
        aliyun.setKey("aliyun");
        aliyun.setEmail("");
        aliyun.setUsername("");
        aliyun.setPassword("");
        aliyun.setImapHost("imap.aliyun.com");
        aliyun.setImapPort(993);
        aliyun.setImapSsl(true);
        aliyun.setSmtpHost("smtp.aliyun.com");
        aliyun.setSmtpPort(465);
        aliyun.setSmtpSsl(true);
        aliyun.setSmtpStartTls(false);
        aliyun.setEnabled(false);
        defaults.add(aliyun);

        EmailAccount gmail = new EmailAccount();
        gmail.setKey("gmail");
        gmail.setEmail("");
        gmail.setUsername("");
        gmail.setPassword("");
        gmail.setImapHost("imap.gmail.com");
        gmail.setImapPort(993);
        gmail.setImapSsl(true);
        gmail.setSmtpHost("smtp.gmail.com");
        gmail.setSmtpPort(587);
        gmail.setSmtpSsl(false);
        gmail.setSmtpStartTls(true);
        gmail.setEnabled(false);
        defaults.add(gmail);

        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(storeFile, defaults);
        } catch (IOException e) {
        }
    }
}
