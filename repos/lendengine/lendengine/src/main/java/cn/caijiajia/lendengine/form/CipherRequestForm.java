package cn.caijiajia.lendengine.form;

import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;

/**
 * Created by heshuyuan on 16/4/7.
 */
public class CipherRequestForm {
    private String context;

    private String version;

    private String bizCode;

    public void validate() {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.isEmpty(context)) {
            sb.append("请求密文不能为空");
        }
        if (StringUtils.isEmpty(version)) {
            sb.append("密钥版本号不能为空");
        }
        if (StringUtils.isEmpty(bizCode)) {
            sb.append("商户号不能为空");
        }
        String error = sb.toString();
        if (!StringUtils.isEmpty(error)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_BIZ_ERROR_CODE, error);
        }
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }
}
