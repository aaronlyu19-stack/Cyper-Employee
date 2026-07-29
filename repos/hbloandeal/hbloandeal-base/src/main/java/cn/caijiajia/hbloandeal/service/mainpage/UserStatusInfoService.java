package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.common.bo.NoTrialInfo;
import cn.caijiajia.hbloandeal.common.bo.PastTrialInfo;
import cn.caijiajia.hbloandeal.common.bo.UserStatusHomePageBo;
import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.UserStatusHomePageEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp.IEnjoyPayAppCardService;
import cn.caijiajia.hbloandeal.service.mainpage.memoization.UserStatusMemoizationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import java.util.Map;

@Slf4j
@Service
public class UserStatusInfoService implements ApplicationContextAware {
    @Autowired
    private UserStatusMemoizationService userStatusMemoizationService;

    @Autowired
    private Configs configs;

    private ApplicationContext applicationContext;

    public UserStatusHomePageBo getUserStatusCardInfo(String uid,String bizType,boolean needReceiveInfo){

        //获取用户具体的审核状态
        UserStatusBo userStatusBo = userStatusMemoizationService.get(uid);
        UserStatusEnum userStatusEnum = userStatusBo.getUserStatus();
        userStatusEnum = transformSpecialEnum(userStatusEnum);

        PastTrialInfo pastTrialInfo = null;
        NoTrialInfo noTrialInfo = null;
        if (needReceiveInfo){
            //根据业务类型获取具体的页面元素
            Map<String,String> enjoyPayAppCard = configs.getEnjoyPayAppBizTypeService();
            String serviceName =  enjoyPayAppCard.get(bizType);
            IEnjoyPayAppCardService enjoyPayAppCardService = applicationContext.getBean(serviceName, IEnjoyPayAppCardService.class);

            if (UserStatusEnum.AUDIT_ACCEPTED.equals(userStatusEnum)){
                pastTrialInfo = enjoyPayAppCardService.pastTrialCard(uid);
            }else {
                noTrialInfo = enjoyPayAppCardService.noTrialCard(transformEnumForLend(userStatusEnum));
            }
        }

        return UserStatusHomePageBo.builder()
                .userStatusHomePageEnum(getUserStatusHomePageEnum(userStatusEnum))
                .extraMessage(null)
                .pastTrialInfo(pastTrialInfo)
                .noTrialInfo(noTrialInfo)
                .build();

    }

    //把具体的申请中流程的枚举转化成统一的枚举
    public String transformEnumForLend (UserStatusEnum userStatusEnum){
        switch (userStatusEnum){
            case CONTRACT:
                return UserStatusHomePageEnum.APPLYING.name();
            case PHOTO:
                return UserStatusHomePageEnum.APPLYING.name();
            case IDENTIFICATION_NO:
                return UserStatusHomePageEnum.APPLYING.name();
            case CREDIT_CARD:
                return UserStatusHomePageEnum.APPLYING.name();
            case COMMON_INFO:
                return UserStatusHomePageEnum.APPLYING.name();
            case VERIFY_MOBILE:
                return UserStatusHomePageEnum.APPLYING.name();
            default:
                return userStatusEnum.name();
        }
    }


    public UserStatusEnum transformSpecialEnum (UserStatusEnum userStatusEnum){
        switch (userStatusEnum){
            case GREY_LIST_SUPPLEMENT:
                return UserStatusEnum.AUTO_AUDITING;
            case PRELOAN:
                return UserStatusEnum.AUTO_AUDITING;
            case VERIFY_MOBILE_NEED_ZHIMA:
                return UserStatusEnum.VERIFY_MOBILE;
            case OVER_TIME:
                return UserStatusEnum.AUDIT_DENIED;
                default:
                    return userStatusEnum;
        }
    }

    public UserStatusHomePageEnum getUserStatusHomePageEnum(UserStatusEnum userStatusEnum){
       switch (userStatusEnum){
           case GUEST:
               return UserStatusHomePageEnum.GUEST;
           case NOT_APPLY:
               return UserStatusHomePageEnum.NOT_APPLY;
           case IN_REAPPLY_TIME:
               return UserStatusHomePageEnum.IN_REAPPLY_TIME;
           case AUTO_AUDITING:
               return UserStatusHomePageEnum.AUTO_AUDITING;
           case AUDIT_DENIED:
               return UserStatusHomePageEnum.AUDIT_DENIED;
           case AUDIT_ACCEPTED:
               return UserStatusHomePageEnum.AUDIT_ACCEPTED;
           case CONTRACT:
               return UserStatusHomePageEnum.CONTRACT;
           case PHOTO:
               return UserStatusHomePageEnum.PHOTO;
           case IDENTIFICATION_NO:
               return UserStatusHomePageEnum.IDENTIFICATION_NO;
           case CREDIT_CARD:
               return UserStatusHomePageEnum.CREDIT_CARD;
           case COMMON_INFO:
               return UserStatusHomePageEnum.COMMON_INFO;
           case VERIFY_MOBILE:
               return UserStatusHomePageEnum.VERIFY_MOBILE;
           case DS_PRE_AUDIT_FAIL:
               return UserStatusHomePageEnum.DS_PRE_AUDIT_FAIL;
           case DS_APPLY_COMMITED:
               return UserStatusHomePageEnum.DS_APPLY_COMMITED;
           case DS_SUCCEED:
               return UserStatusHomePageEnum.DS_SUCCEED;
           default:
               return null;
       }
    }

    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}
