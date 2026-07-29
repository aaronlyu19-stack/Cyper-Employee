package cn.caijiajia.channelcore.dal.mybatis.model;

public class EncryptDecryptConfigWithBLOBs extends EncryptDecryptConfig {
    private String innerPrk;

    private String extInfo;

    public String getInnerPrk() {
        return innerPrk;
    }

    public void setInnerPrk(String innerPrk) {
        this.innerPrk = innerPrk;
    }

    public String getExtInfo() {
        return extInfo;
    }

    public void setExtInfo(String extInfo) {
        this.extInfo = extInfo;
    }
}