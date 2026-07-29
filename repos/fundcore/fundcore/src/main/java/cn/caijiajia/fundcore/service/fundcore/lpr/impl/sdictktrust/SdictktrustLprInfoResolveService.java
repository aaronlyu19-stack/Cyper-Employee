package cn.caijiajia.fundcore.service.fundcore.lpr.impl.sdictktrust;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.LprQueryParam;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.ErrorResponse.LPR_NOT_EXIST_ERROR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.LPR_NOT_EXIST_ERROR_MSG;

/**
 * 默认Lpr操作实现
 *
 * @author GengZhuozhuo
 * @date 2019-10-15
 */
@Slf4j
@Service(value = "sdictktrustLprInfoResolveService")
public class SdictktrustLprInfoResolveService {

    /**
     * redis中lpr信息过期时间
     */
    private static final Integer LPR_INFO_EFFTIVE_INTERVAL = 30;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    @Autowired
    private CommonService commonService;

    public void saveLprInfo() {
        String bankName = getBankName();
        if (commonService.isDarkness(bankName)) {
            // 黑暗期

            log.info("Darkness, get lpr info from fund, bank={}", bankName);
            return;
        }

        LprQueryResult lprQueryResult = fundGatewayAdaptor.sendMsg(getBankName(), TransCodeEnum.QUERY_LPR, JSON.toJSONString(LprQueryParam.builder().build()), LprQueryResult.class);

        if (lprQueryResult == null) {
            log.warn("{}获取lpr信息失败，未获取到返回报文", bankName);
            throw new CjjClientException(ErrorResponse.LPR_QUERY_ERROR_CODE,
                    ErrorResponse.LPR_QUERY_ERROR_MSG);

        } else if (StatusEnum.SUCCESS.equals(lprQueryResult.getStatus())
                && StringUtils.isNotBlank(lprQueryResult.getPublishDate())
                && StringUtils.isNotBlank(lprQueryResult.getBaseRate())) {
            // 更新redis中lpr信息
            String lprKey = String.join(":", "fundcore", "lprInfo", getBankName());
            redisClient.getRedisOps().opsForValue().set(lprKey, JSONObject.toJSONString(lprQueryResult), LPR_INFO_EFFTIVE_INTERVAL, TimeUnit.DAYS);

            log.info("Redis save lpr info lprValue = {}", redisClient.get(lprKey));

            return;
        }

        log.warn("{}获取lpr信息失败，返回报文：{}", getBankName(), lprQueryResult);
        throw new CjjClientException(ErrorResponse.LPR_QUERY_ERROR_CODE,
                ErrorResponse.LPR_QUERY_ERROR_MSG);
    }

    /**
     * 从redis中查对应的lpr费率
     *
     * @return
     */
    public LprQueryResult getLprInfo() {
        String lprKey = String.join(":", "fundcore", "lprInfo", getBankName());
        String lprValue = redisClient.get(lprKey);

        if (StringUtils.isBlank(lprValue)) {
            // redis中LPR不存在
            log.warn("bank={}，key={}，redis中lpr费率为null，value={}",  getBankName(), lprKey, lprValue);
            throw new CjjClientException(LPR_NOT_EXIST_ERROR_CODE, LPR_NOT_EXIST_ERROR_MSG);
        }

        log.info("Get lpr info value = {}", lprValue);
        return JSONObject.parseObject(lprValue, LprQueryResult.class);
    }

    private String getBankName() {
        return BankEnum.SDICTKTRUST.name();
    }

}
