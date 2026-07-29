package cn.caijiajia.lendengine.service.sequence;

import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.alibaba.csp.sentinel.util.AssertUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;

@Service
public class LeCusOrderNoService {

    /**
     * 从2020年开始
     */
    private final static char[] years = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
            'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
            'U', 'V', 'W', 'X', 'Y', 'Z'};
    /**
     * 月
     */
    private final static char[] months = new char[]{'1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C'};
    /**
     * 日
     */
    private final static char[] days = new char[]{'1', '2', '3', '4', '5', '6', '7', '8', '9',
            'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V'};
    private final static int SECONDS_COUNT = 60;
    private final static int CUSTOMER_BIT = 8;
    private final static int YEAR_START = 2020;
    Logger logger = LoggerFactory.getLogger(LeCusOrderNoService.class);
    @Autowired
    LoanWrapperService loanWrapperService;

    @Autowired
    private PersonasFeignClient personasFeignClient;

    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;

    /**
     * * cusOrderNo=客户号后8位+年月日3位缩编码+当日秒数5位（不足前面补0，最大值86400）=16位编码
     * * <p>
     * * 年：从2020年开始依次从0~9,A~Z 顺序递增。可以支撑36年，占用1位（如果考虑大小写区分，可以额外再支撑26年）
     * * <p>
     * * 月：1~12依次对应1,2,3,4,5,6,7,8,9,A,B,C，占用1位
     * * <p>
     * * 日：1~31号，1~9 对应数字1~9，10~31 用A~Z字母依次对应，占用1位
     * * <p>
     * * 5位当日秒数：每日日从0点开始算，次日重置。最大值为86400,不足5位，前面补0。
     * * <p>
     * * 举例:客户号0159777544在2020年5月7号23点34分12秒，发起的一笔订单，生成的客户订单号为:5977754405784852
     * * <p>
     * * 客户号0159777544在2032年11月27号23点34分12秒，发起的一笔订单，生成的客户订单号为:59777544BBR84852
     *
     * @param uid
     * @return
     */
    public String generateCusOrderNo(String uid) {
        AssertUtil.notNull(uid, "uid不可为空!");

        CustomerInfoReq req = CustomerInfoReq.builder()
                .uid(uid)
                .build();
        CustomerInfoRes customerInfoRes;
        if (GrayUtil.inGray(uid)) {
            customerInfoRes = customerFeignClientProxy.queryCustomerInfo(req);
        } else {
            customerInfoRes = personasFeignClient.queryCustomerInfo(req);
        }
        if (ObjectUtils.isEmpty(customerInfoRes) || StringUtils.isEmpty(customerInfoRes.getCustomerNo())) {
            logger.info("customerResp:{}", JSON.toJSONString(customerInfoRes));
            throw new CjjClientException(ErrorRspCode.SEQUENCE_CUS_ORDER_NO_ERROR.getCode(), "无法获取customerNo");
        }
        // todo 稳定后这里的try catch要去掉
        try {
            String customerNo = customerInfoRes.getCustomerNo();
            LocalDateTime localDateTime = LocalDateTime.now();
            int current_seconds_from_0 = localDateTime.getHour() * SECONDS_COUNT * SECONDS_COUNT + localDateTime.getMinute() * SECONDS_COUNT + localDateTime.getSecond();
            StringBuilder sb = new StringBuilder();
            //String cusNo = StringUtils.length(customerNo) > CUSTOMER_BIT ? customerNo.substring(customerNo.length() - CUSTOMER_BIT) : Strings.padStart(customerNo, CUSTOMER_BIT, '0');
            String cusNo = StringUtils.length(customerNo) > CUSTOMER_BIT ?
                    (StringUtils.length(customerNo) > CUSTOMER_BIT + 1 ? customerNo.substring(2) : customerNo.substring(1)) : Strings.padStart(customerNo, CUSTOMER_BIT, '0');
            sb.append(cusNo)
                    .append(years[localDateTime.getYear() - YEAR_START])
                    .append(months[localDateTime.getMonthValue() - 1])
                    .append(days[localDateTime.getDayOfMonth() - 1])
                    .append(Strings.padStart(Integer.toString(current_seconds_from_0), 5, '0'));
            return sb.toString();
        } catch (Exception e) {
            logger.warn("生成客户序列号异常！", e);
            return null;
        }
    }


    public String generateCusOrderNoV2(String uid, String customerNo) {
        AssertUtil.notNull(uid, "uid 不可为空!");
        AssertUtil.notNull(customerNo, "customerNo 不可为空!");
        LocalDateTime localDateTime = LocalDateTime.now();
        int current_seconds_from_0 = localDateTime.getHour() * SECONDS_COUNT * SECONDS_COUNT + localDateTime.getMinute() * SECONDS_COUNT + localDateTime.getSecond();
        StringBuilder sb = new StringBuilder();
        //String cusNo = StringUtils.length(customerNo) > CUSTOMER_BIT ? customerNo.substring(customerNo.length() - CUSTOMER_BIT) : Strings.padStart(customerNo, CUSTOMER_BIT, '0');
        String cusNo = StringUtils.length(customerNo) > CUSTOMER_BIT ?
                (StringUtils.length(customerNo) > CUSTOMER_BIT + 1 ? customerNo.substring(2) : customerNo.substring(1)) : Strings.padStart(customerNo, CUSTOMER_BIT, '0');
        sb.append(cusNo)
                .append(years[localDateTime.getYear() - YEAR_START])
                .append(months[localDateTime.getMonthValue() - 1])
                .append(days[localDateTime.getDayOfMonth() - 1])
                .append(Strings.padStart(Integer.toString(current_seconds_from_0), 5, '0'));
        return sb.toString();
    }

}
