package cn.caijiajia.payment.form;

/**
 * Created by roderickWang on 1/10/16.
 */
public class RecallBatchUserPayForm {
    //响应码	Char(4)	1001 回盘文件生成成功，其余为失败
    private String responseCode;
    //描述	Varchar(120)	UTF-8格式中文应答信息
    private String message;
    //商户号	Char(15)
    private String merId;
    //原始文件名	Varchar(40)	格式为：MERID_YYYYMMDD_XXXXXX_Q.txt
    private String orFileName;
    //下载文件名	Varchar(40)	格式为：MERID_YYYYMMDD_XXXXXX_P.txt
    private String fileName;
    //签名密文	Char(256)	验签明文：responseCode+message+merId+orFileName+ fileName
    private String chkValue;

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMerId() {
        return merId;
    }

    public void setMerId(String merId) {
        this.merId = merId;
    }

    public String getOrFileName() {
        return orFileName;
    }

    public void setOrFileName(String orFileName) {
        this.orFileName = orFileName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getChkValue() {
        return chkValue;
    }

    public void setChkValue(String chkValue) {
        this.chkValue = chkValue;
    }
}
