package cn.caijiajia.payment.form;


import javax.validation.constraints.NotBlank;

/**
 * Created by roderickWang on 4/8/16.
 */
public class BankCodeForm {

    @NotBlank
    private String bankCode;

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
}
