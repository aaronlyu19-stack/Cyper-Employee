package cn.caijiajia.channelcore.service.consts;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by liujianyang on 17/12/25.
 */
@AllArgsConstructor
@Getter
public enum ContractTypeEnum {

    ALL_CONTRACT("所有合同"),
    BIND_CARD("绑卡合同"),
    USER_REGISTER("用户注册合同"),
    LEND("借款合同"),
    REPAY("还款合同"),
    EQUITY("权益合同"),
    CREDIT_APPLY("授信申请"),
    AMC("AMC合同")
    ;

    private String desc;

    static List<String> contractTypes=new ArrayList<>();
    static {
        contractTypes.add(ALL_CONTRACT.name());
        contractTypes.add(BIND_CARD.name());
        contractTypes.add(USER_REGISTER.name());
        contractTypes.add(LEND.name());
        contractTypes.add(REPAY.name());
        contractTypes.add(CREDIT_APPLY.name());
        contractTypes.add(EQUITY.name());
    }

    /**
     * 要过滤的协议类型
     */
    public static List<String> filterContractType = Lists.newArrayList(CREDIT_APPLY.name(),BIND_CARD.name(), LEND.name());

    public static ContractTypeEnum getContractType(String contractPage) {
        //1：补充信息页 2：审批结果页 3：绑卡页面 4：账单页面
        ContractTypeEnum contractTypeEnum = null;
        switch (contractPage) {
            case "1":
                contractTypeEnum = ContractTypeEnum.USER_REGISTER;
                break;
            case "2":
                contractTypeEnum = ContractTypeEnum.LEND;
                break;
            case "3":
                contractTypeEnum = ContractTypeEnum.BIND_CARD;
                break;
            case "4":
                contractTypeEnum = ContractTypeEnum.REPAY;
                break;
            case "5":
                contractTypeEnum = ContractTypeEnum.CREDIT_APPLY;
                break;
            case "6":
                contractTypeEnum = ContractTypeEnum.EQUITY;
                break;
        }
        if (contractTypeEnum == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CONTRACT_PAGE_ERROR_CODE);
        }
        return contractTypeEnum;
    }

    public static ContractTypeEnum fromValue(String value){
        if(StringUtils.isEmpty(value)){
            return null;
        }
        for (ContractTypeEnum contractTypeEnum : ContractTypeEnum.values()){
            if( contractTypeEnum.toString().equals(value)){
                return contractTypeEnum;
            }
        }
        return null;
    }

    public static String getContractPage(ContractTypeEnum contractTypeEnum) {
        //1：补充信息页 2：审批结果页 3：绑卡页面 4：账单页面
        String contractTypePage = null;
        switch (contractTypeEnum) {
            case USER_REGISTER:
                contractTypePage = "1";
                break;
            case LEND:
                contractTypePage = "2";
                break;
            case BIND_CARD:
                contractTypePage = "3";
                break;
            case REPAY:
                contractTypePage = "4";
                break;
            case CREDIT_APPLY:
                contractTypePage = "5";
                break;
            case EQUITY:
                contractTypePage = "6";
                break;
        }
        if (contractTypePage == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CONTRACT_PAGE_ERROR_CODE);
        }
        return contractTypePage;
    }

    public static boolean isContainScene(String scene) {
        return contractTypes.contains(scene);
    }


}
