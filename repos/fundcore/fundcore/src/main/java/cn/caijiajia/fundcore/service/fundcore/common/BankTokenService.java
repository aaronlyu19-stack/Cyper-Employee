package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liuchenglong
 * @date 2023/05/18/14:16
 */
@Service
public class BankTokenService {

    @Autowired
    private Configs configs;

    @Autowired
    private CommonService commonService;

    public String getBankToken(String bank) {
        Map<String, Object> bankTokenInfo = configs.getGetBankTokenInfo();
        if (MapUtils.isEmpty(configs.getGetBankTokenInfo()) || !bankTokenInfo.containsKey(bank)) {
            return null;
        }
        String accessToken = commonService.getAccessToken(bank);
        if (StringUtils.isNotBlank(accessToken)) {
            return accessToken;
        }
        throw new CjjClientException(ErrorResponse.OBTAIN_ERROR_CODE, "Token not obtained");
    }
}
