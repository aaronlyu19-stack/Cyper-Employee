package cn.caijiajia.channelcore.dal.mybatis.model;

import java.util.Date;

public class EncryptDecryptConfig {
    private Long id;

    private String type;

    private String channel;

    private String signEncryptType;

    private String encoding;

    private Boolean encryptConfig;

    private String innerPuk;

    private String outerPuk;

    private Boolean sign;

    private String signType;

    private String signAlgorithm;

    private String signFields;

    private String signFieldPath;

    private String signField;

    private String signEncoding;

    private Boolean encrypt;

    private String encryptType;

    private String encryptAlgorithm;

    private String secureRandomAlgorithm;

    private String encryptFieldPath;

    private String encryptKeyFieldPath;

    private String encryptKeyAlgorithm;

    private String methodFieldPath;

    private Date createdAt;

    private String createBy;

    private Date updatedAt;

    private String updateBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getSignEncryptType() {
        return signEncryptType;
    }

    public void setSignEncryptType(String signEncryptType) {
        this.signEncryptType = signEncryptType;
    }

    public String getEncoding() {
        return encoding;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    public Boolean getEncryptConfig() {
        return encryptConfig;
    }

    public void setEncryptConfig(Boolean encryptConfig) {
        this.encryptConfig = encryptConfig;
    }

    public String getInnerPuk() {
        return innerPuk;
    }

    public void setInnerPuk(String innerPuk) {
        this.innerPuk = innerPuk;
    }

    public String getOuterPuk() {
        return outerPuk;
    }

    public void setOuterPuk(String outerPuk) {
        this.outerPuk = outerPuk;
    }

    public Boolean getSign() {
        return sign;
    }

    public void setSign(Boolean sign) {
        this.sign = sign;
    }

    public String getSignType() {
        return signType;
    }

    public void setSignType(String signType) {
        this.signType = signType;
    }

    public String getSignAlgorithm() {
        return signAlgorithm;
    }

    public void setSignAlgorithm(String signAlgorithm) {
        this.signAlgorithm = signAlgorithm;
    }

    public String getSignFields() {
        return signFields;
    }

    public void setSignFields(String signFields) {
        this.signFields = signFields;
    }

    public String getSignFieldPath() {
        return signFieldPath;
    }

    public void setSignFieldPath(String signFieldPath) {
        this.signFieldPath = signFieldPath;
    }

    public String getSignField() {
        return signField;
    }

    public void setSignField(String signField) {
        this.signField = signField;
    }

    public String getSignEncoding() {
        return signEncoding;
    }

    public void setSignEncoding(String signEncoding) {
        this.signEncoding = signEncoding;
    }

    public Boolean getEncrypt() {
        return encrypt;
    }

    public void setEncrypt(Boolean encrypt) {
        this.encrypt = encrypt;
    }

    public String getEncryptType() {
        return encryptType;
    }

    public void setEncryptType(String encryptType) {
        this.encryptType = encryptType;
    }

    public String getEncryptAlgorithm() {
        return encryptAlgorithm;
    }

    public void setEncryptAlgorithm(String encryptAlgorithm) {
        this.encryptAlgorithm = encryptAlgorithm;
    }

    public String getSecureRandomAlgorithm() {
        return secureRandomAlgorithm;
    }

    public void setSecureRandomAlgorithm(String secureRandomAlgorithm) {
        this.secureRandomAlgorithm = secureRandomAlgorithm;
    }

    public String getEncryptFieldPath() {
        return encryptFieldPath;
    }

    public void setEncryptFieldPath(String encryptFieldPath) {
        this.encryptFieldPath = encryptFieldPath;
    }

    public String getEncryptKeyFieldPath() {
        return encryptKeyFieldPath;
    }

    public void setEncryptKeyFieldPath(String encryptKeyFieldPath) {
        this.encryptKeyFieldPath = encryptKeyFieldPath;
    }

    public String getEncryptKeyAlgorithm() {
        return encryptKeyAlgorithm;
    }

    public void setEncryptKeyAlgorithm(String encryptKeyAlgorithm) {
        this.encryptKeyAlgorithm = encryptKeyAlgorithm;
    }

    public String getMethodFieldPath() {
        return methodFieldPath;
    }

    public void setMethodFieldPath(String methodFieldPath) {
        this.methodFieldPath = methodFieldPath;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }
}