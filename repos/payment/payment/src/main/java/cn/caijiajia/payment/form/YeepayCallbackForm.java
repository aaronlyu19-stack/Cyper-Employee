package cn.caijiajia.payment.form;

import javax.validation.constraints.NotNull;

/**
 * 
 * @author chencheng
 */
public class YeepayCallbackForm {

	@NotNull
    private String data;
	
	@NotNull
    private String encryptkey;

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	public String getEncryptkey() {
		return encryptkey;
	}

	public void setEncryptkey(String encryptkey) {
		this.encryptkey = encryptkey;
	}

	@Override
	public String toString() {
		return "YeepayCallbackForm [data=" + data + ", encryptkey=" + encryptkey + "]";
	}

	

	
	
}
