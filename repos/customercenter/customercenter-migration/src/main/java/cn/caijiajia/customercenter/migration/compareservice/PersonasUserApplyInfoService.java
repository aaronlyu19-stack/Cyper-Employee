package cn.caijiajia.customercenter.migration.compareservice;

import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.customercenter.migration.synservice.HandleCharacterService;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * personas 用户申请信息服务
 *
 * @author 付晓飞
 * @date 2024/9/2 下午5:11
 */
@Component
@Slf4j
public class PersonasUserApplyInfoService {

    @Resource
    private HandleCharacterService handleCharacterService;

    /**
     * 根据uid获取当前用户的申请信息
     *
     * @param
     * @return
     */
    public UserApplyInfoResp getLatestUserApplyInfo(UserApplyInfo data) {
        if (data == null) {
            return null;
        }
//        if (data.getMobile() == null) {
//            UserVo userVo = userFeignClient.getUserInfo(data.getUid());
//            if (userVo != null) {
//                for (UserApplyInfo userApplyInfo : userApplyInfos) {
//                    userApplyInfo.setMobile(userVo.getMobile());
//                }
//            }
//        }

        //add by stephen,把查询出来的身份证有效期格式化
        parseCardValidDate(data);
        UserApplyInfoResp userApplyInfoResp = new UserApplyInfoResp();
        BeanUtils.copyProperties(data, userApplyInfoResp);
        handleCharacterService.filterUserApplyInfo(userApplyInfoResp);

        //配合影像系统改造。
//        handleIdCard(userApplyInfoResp);
        return handleEmptyProp(userApplyInfoResp);
    }

    public UserApplyInfoResp handleEmptyProp(UserApplyInfoResp userApplyInfoResp) {
        String identificationNo = userApplyInfoResp.getIdentificationNo();
        if (StringUtils.isNotBlank(identificationNo)) {
//                    && StringUtils.isEmpty(userApplyInfoResp.getSex())) {
            int val = userApplyInfoResp.getIdentificationNo().charAt(userApplyInfoResp.getIdentificationNo().length() - 2) - '0';
            userApplyInfoResp.setSex(val % 2 == 0 ? "女" : "男");
        }
//        userApplyInfoResp.setResidence(StringUtils.replace(userApplyInfoResp.getResidence(), "/", ""));
        return userApplyInfoResp;
    }

    /**
     * 统一日期格式化为"yyyy.MM.dd-yyyy.MM.dd"
     * @param userApplyInfo     进件信息
     */
    private void parseCardValidDate(UserApplyInfo userApplyInfo) {
        String cardValidDate = userApplyInfo.getCardValidDate();
        if (!StringUtils.isEmpty(cardValidDate) && cardValidDate.contains("-")) {
            String[] split = userApplyInfo.getCardValidDate().split("-");
            if (split.length >= 2) {
                String cardValidDateBegin = split[0];
                String cardValidDateEnd = split[1];
                try {
                    cardValidDateBegin = parseDate(cardValidDateBegin);
                    cardValidDateEnd = parseDate(cardValidDateEnd);
                } finally {
                    userApplyInfo.setCardValidDateBegin(cardValidDateBegin);
                    userApplyInfo.setCardValidDateEnd(cardValidDateEnd);
                    userApplyInfo.setCardValidDate(cardValidDateBegin + "-" + cardValidDateEnd);
                }
            }
        }
    }

    public static String parseDate(String validDateStr){
        SimpleDateFormat sf1 = new SimpleDateFormat("yyyy.MM.dd");
        Date validDate = null;
        try {
            if (!validDateStr.contains("长期")){
                validDate = sf1.parse(validDateStr);
                //可能原来的格式是2008.5.5,下面一句格式化成标准的2008.05.05
                validDateStr = sf1.format(validDate);
            }
        } catch (ParseException e) {
            SimpleDateFormat sf2 = new SimpleDateFormat("yyyyMMdd");
            try {
                if (!validDateStr.contains("长期")){
                    validDate = sf2.parse(validDateStr);
                    validDateStr = sf1.format(validDate);
                }
            } catch (Exception e1) {
                log.info("saveUserApplyInfo validDate:{}", validDate);
            }
        }
        return validDateStr;
    }


    /**
     * idCardFront，和idCardBack去影像系统中拿最新的。
     * 以后要推动改造，不能用进件信息里面的idCardFront，和idCardBack
     */
//    private void handleIdCard(UserApplyInfoResp userApplyInfoResp) {
//        // 需要的时候再查询，减少对影像系统的压力。
//        if (Objects.equals(configs.getIdCardId(), 1)) {
//            IdcardImageResp lastIdCardPhoto = imagedataFeignClient.getLastIdCardPhoto(userApplyInfoResp.getUid());
//            if (lastIdCardPhoto != null) {
//                userApplyInfoResp.setIdCardFront(lastIdCardPhoto.getIdcardFront());
//                userApplyInfoResp.setIdCardBack(lastIdCardPhoto.getIdcardBack());
//            }
//        } else if (Objects.equals(configs.getIdCardId(), 2)) {
//            // 切2的时候，一定要是全量双写。
//            //要求使用方判断，如果为空就兜底去影像系统获取。
//            //这里清空，就让他始终走兜底逻辑。
//            userApplyInfoResp.setIdCardFront(null);
//            userApplyInfoResp.setIdCardBack(null);
//        } else if (Objects.equals(configs.getIdCardId(), 3)) {
//            // 超时重试优化
//            try {
//                log.info("开始异步访问imagedata");
//                Future<IdcardImageResp> submitResult = taskExecutorForQueryImage.submit(() -> imagedataFeignClient.getLastIdCardPhoto(userApplyInfoResp.getUid()));
//                IdcardImageResp idcardImageResp = submitResult.get(1, TimeUnit.SECONDS);
//                log.info("异步访问imagedata结束");
//                if(idcardImageResp != null){
//                    userApplyInfoResp.setIdCardFront(idcardImageResp.getIdcardFront());
//                    userApplyInfoResp.setIdCardBack(idcardImageResp.getIdcardBack());
//                }
//            }catch (Exception e){
//                log.info("查询imagedata失败", e);
//                IdcardImageResp lastIdCardPhoto = imagedataFeignClient.getLastIdCardPhoto(userApplyInfoResp.getUid());
//                if (lastIdCardPhoto != null) {
//                    userApplyInfoResp.setIdCardFront(lastIdCardPhoto.getIdcardFront());
//                    userApplyInfoResp.setIdCardBack(lastIdCardPhoto.getIdcardBack());
//                }
//                log.info("查询imagedata重试结束！");
//            }
//        }
//    }
}
