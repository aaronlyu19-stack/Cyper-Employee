/**
 *
 */
package cn.caijiajia.user.form;


import javax.validation.constraints.NotBlank;

/**
 * @author gogogo
 */
public class OpenLoginForm {
    @NotBlank
    private String mobile;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}
