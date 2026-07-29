package cn.caijiajia.fundcore.service.fundcore.risk;

import cn.caijiajia.bankgateway.common.constant.MissingDataEnum;
import cn.caijiajia.bankgateway.common.req.QueryAdmissionResultReq;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.EmojiUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CommonAdmissionService implements IAdmissionService {

    @Autowired
    protected ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @Autowired
    private Configs configs;

    @Override
    public List<MissingDataEnum> queryMissingData(QueryAdmissionResultReq req) {
        List<MissingDataEnum> missingDataEnumList = new ArrayList<>();
        try {
            UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(req.getUid());
            USER_INFO.set(userApplyInfoResp);
            // 检查用户信息
            if(userApplyInfoResp == null) {
                missingDataEnumList.add(MissingDataEnum.USER_INFO_EMPTY);
                return missingDataEnumList;
            }
            // 检查名称
            if (StringUtils.isBlank(userApplyInfoResp.getName())) {
                missingDataEnumList.add(MissingDataEnum.NO_NAME);
            }
            // 检查身份证号
            if (StringUtils.isBlank(userApplyInfoResp.getIdentificationNo())) {
                missingDataEnumList.add(MissingDataEnum.NO_ID_NO);
            }
            // 检查手机号
            if (StringUtils.isBlank(userApplyInfoResp.getMobile())) {
                missingDataEnumList.add(MissingDataEnum.NO_MOBILE);
            }
            if (StringUtils.isNotBlank(userApplyInfoResp.getMobile()) && userApplyInfoResp.getMobile().length() != 11) {
                missingDataEnumList.add(MissingDataEnum.MOBILE_ERROR);
            }
        } catch (Exception e) {
            log.warn("获取用户准入结果出错, 请求参数:{}", JSONObject.toJSONString(req), e);
            missingDataEnumList.add(MissingDataEnum.USER_INFO_EMPTY);
        }
        return missingDataEnumList;
    }

    /**
     * 检查公司名称
     * @param missingDataEnumList
     */
    public void checkCompanyName(List<MissingDataEnum> missingDataEnumList) {
        UserApplyInfoResp userInfo = USER_INFO.get();
        Optional.ofNullable(userInfo).ifPresent(user -> {
            String filterCompanyName = EmojiUtil.filter(userInfo.getCompanyName());
            if (StringUtils.isBlank(filterCompanyName) || filterCompanyName.length() != userInfo.getCompanyName().length()) {
                missingDataEnumList.add(MissingDataEnum.COMPANY_NAME_ERROR_OR_EMPTY);
            }
        });
    }

    /**
     * 检查身份证是否过期
     */
    public void checkCardIdIsUnPass(List<MissingDataEnum> missingDataEnumList) {
        UserApplyInfoResp userInfo = USER_INFO.get();
        Optional.ofNullable(userInfo).ifPresent(user -> {
            String cardValidDate = user.getCardValidDate();
            if (StringUtils.isEmpty(cardValidDate)) {
                missingDataEnumList.add(MissingDataEnum.ID_CARD_EXPIRE);
            } else {
                String[] strings = cardValidDate.split("-");
                if (strings.length > 1) {
                    String validDate = StringUtils.equals("长期", strings[1]) ? "21000101" : strings[1].replace(".", "");
                    if (DateUtils.stringToDate(validDate, DateStyle.YYYYMMDD).compareTo(new Date()) <= 0) {
                        missingDataEnumList.add(MissingDataEnum.ID_CARD_EXPIRE);
                    }
                } else {
                    missingDataEnumList.add(MissingDataEnum.ID_CARD_EXPIRE);
                }
            }
        });
    }

    /**
     * 检查联系人
     */
    public void checkContactIsUnPass(List<MissingDataEnum> missingDataEnumList) {
        UserApplyInfoResp userInfo = USER_INFO.get();
        Optional.ofNullable(userInfo).ifPresent(user -> {
            String filterCloseName = EmojiUtil.filter(userInfo.getCloseName());
            String filterCommonName = EmojiUtil.filter(userInfo.getCommonName());
            String closeMobile = userInfo.getCloseMobile();
            String commonMobile = userInfo.getCommonMobile();
            boolean checkContact = StringUtils.isNotBlank(filterCloseName) && StringUtils.isNotBlank(closeMobile) && !closeMobile.equals(userInfo.getMobile())
                    && StringUtils.isNotBlank(filterCommonName) && StringUtils.isNotBlank(commonMobile) && !commonMobile.equals(userInfo.getMobile());
            if (!checkContact) {
                missingDataEnumList.add(MissingDataEnum.LESS_THAN_TWO_CONTACT);
            }
        });
    }

    /**
     * 检查是否有支持的借记卡
     * @param missingDataEnumList
     */
    public void checkDebitCardIsUnPass(List<MissingDataEnum> missingDataEnumList) {
        UserApplyInfoResp userInfo = USER_INFO.get();
        Optional.ofNullable(userInfo).ifPresent(user -> {
            Function[] functions = {Function.BALANCE_TRANSFER};
            CardType[] cardTypes = {CardType.DEBIT};
            List<CustomerCardInfoBo> cardInfoList = fundCoreCustomerCardService.getCardInfoList(user.getUid(), functions, cardTypes, true, null);
            Optional.ofNullable(cardInfoList).ifPresent(cardVos -> {
                JSONArray array = configs.getCardSupportBanks().getJSONArray(DbKeyThreadlocalStore.getBankThreadLocal());
                if (array != null) {
                    List<String> supportCards = array.toJavaList(String.class);
                    long count = cardVos.stream().filter(cardVo -> supportCards.contains(cardVo.getBankName())).count();
                    if (count < 1) {
                        missingDataEnumList.add(MissingDataEnum.NO_SUPPORT_DEBIT_CARD);
                    }
                }
            });
        });
    }

    public void checkMarriageIsUnpass(List<MissingDataEnum> missingDataEnumList) {
        UserApplyInfoResp userInfo = USER_INFO.get();
        Optional.ofNullable(userInfo).ifPresent(user -> {
            String marriage = user.getMarriage();
            if (StringUtils.isEmpty(marriage)) {
                missingDataEnumList.add(MissingDataEnum.MARRIAGE_ERROR_OR_EMPTY);
            }
        });
    }
}
