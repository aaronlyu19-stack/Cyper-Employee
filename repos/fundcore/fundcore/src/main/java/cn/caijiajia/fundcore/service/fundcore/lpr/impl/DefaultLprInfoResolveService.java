package cn.caijiajia.fundcore.service.fundcore.lpr.impl;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.LprQueryParam;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.lpr.ILprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.redis.client.RedisClient;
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
@Service(value = "defaultLprInfoResolveService")
public class DefaultLprInfoResolveService implements ILprInfoResolveService {

    /**
     * redis中lpr信息过期时间
     */
    private static final Integer LPR_INFO_EFFTIVE_INTERVAL = 365;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    @Autowired
    private CommonService commonService;
    @Autowired
    private Configs configs;

    @Override
    public void saveLprInfo(LprQueryParam lprParam) {

        if (commonService.isDarkness(lprParam.getBank())) {
            // 黑暗期

            log.info("Darkness, get lpr info from fund, bank={}", lprParam.getBank());
            return;
        }

        if (StringUtils.isBlank(lprParam.getBank())) {
            log.warn("获取lpr信息参数错误，资方code不能为null, param={}", lprParam);
            throw new CjjClientException(ErrorResponse.LPR_QUERY_ERROR_CODE,
                    ErrorResponse.LPR_QUERY_ERROR_MSG);
        }

        //增加token
        if (configs.getGetBankTokenInfo().containsKey(lprParam.getBank())) {
            String accessToken = commonService.getAccessToken(lprParam.getBank());
            if (StringUtils.isNotBlank(accessToken)) {
                lprParam.setToken(accessToken);
            }
        }

        LprQueryResult lprQueryResult = fundGatewayAdaptor.sendMsg(lprParam.getBank(), TransCodeEnum.QUERY_LPR, JSONObject.toJSONString(lprParam), LprQueryResult.class);

        if (lprQueryResult == null) {
            log.warn("{}获取lpr信息失败，未获取到返回报文", lprParam.getBank());
            throw new CjjClientException(ErrorResponse.LPR_QUERY_ERROR_CODE,
                    ErrorResponse.LPR_QUERY_ERROR_MSG);

        } else if (StatusEnum.SUCCESS.equals(lprQueryResult.getStatus())
                && StringUtils.isNotBlank(lprQueryResult.getPublishDate())
                && StringUtils.isNotBlank(lprQueryResult.getBaseRate())) {
            // 更新redis中lpr信息
            String lprKey = String.join(":", "fundcore", "lprInfo", lprParam.getBank());
            redisClient.getRedisOps().opsForValue().set(lprKey, JSONObject.toJSONString(lprQueryResult), LPR_INFO_EFFTIVE_INTERVAL, TimeUnit.DAYS);

            log.info("Redis save lpr info lprValue = {}", redisClient.get(lprKey));

            return;
        }

        log.warn("{}获取lpr信息失败，返回报文：{}", lprParam.getBank(), lprQueryResult);
        throw new CjjClientException(ErrorResponse.LPR_QUERY_ERROR_CODE,
                ErrorResponse.LPR_QUERY_ERROR_MSG);
    }

    /**
     * 根据bank从redis中查对应的lpr费率
     *
     * @param bank
     * @return
     */
    @Override
    public LprQueryResult getLprInfo(String bank) {
        String lprKey = String.join(":", "fundcore", "lprInfo", bank);
        String lprValue = redisClient.get(lprKey);

        if (StringUtils.isBlank(lprValue)) {
            // redis中LPR不存在
            log.warn("bank={}，key={}，redis中lpr费率为null，value={}", bank, lprKey, lprValue);
            throw new CjjClientException(LPR_NOT_EXIST_ERROR_CODE, LPR_NOT_EXIST_ERROR_MSG);
        }

        log.info("Get lpr info value = {}", lprValue);
        return JSONObject.parseObject(lprValue, LprQueryResult.class);
    }
    /**
     * 根据bank从redis中查对应的lpr费率
     *
     * @param bank
     * @return
     */
    @Override
    public LprQueryResult getLprInfoDefault(String bank,String DefaultBank) {
        String lprKey = String.join(":", "fundcore", "lprInfo", bank);
        String lprValue = redisClient.get(lprKey);
        if (StringUtils.isBlank(lprValue)) {
            // redis中LPR不存在,取默认
            lprKey = String.join(":", "fundcore", "lprInfo", DefaultBank);
            lprValue = redisClient.get(lprKey);
        }
        log.info("getLprInfoDefault info value = {}，lprKey={},bank={}", lprValue,lprKey,bank);
        return JSONObject.parseObject(lprValue, LprQueryResult.class);
    }
}
