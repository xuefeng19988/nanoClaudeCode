package webber.vsb.agent.email;

public class EmailAccount {
    private String key;
    private String email;
    private String username;
    private String password;
    private String imapHost;
    private int imapPort;
    private boolean imapSsl;
    private String smtpHost;
    private int smtpPort;
    private boolean smtpSsl;
    private boolean smtpStartTls;
    private boolean enabled;

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getImapHost() { return imapHost; }
    public void setImapHost(String imapHost) { this.imapHost = imapHost; }
    public int getImapPort() { return imapPort; }
    public void setImapPort(int imapPort) { this.imapPort = imapPort; }
    public boolean isImapSsl() { return imapSsl; }
    public void setImapSsl(boolean imapSsl) { this.imapSsl = imapSsl; }
    public String getSmtpHost() { return smtpHost; }
    public void setSmtpHost(String smtpHost) { this.smtpHost = smtpHost; }
    public int getSmtpPort() { return smtpPort; }
    public void setSmtpPort(int smtpPort) { this.smtpPort = smtpPort; }
    public boolean isSmtpSsl() { return smtpSsl; }
    public void setSmtpSsl(boolean smtpSsl) { this.smtpSsl = smtpSsl; }
    public boolean isSmtpStartTls() { return smtpStartTls; }
    public void setSmtpStartTls(boolean smtpStartTls) { this.smtpStartTls = smtpStartTls; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
