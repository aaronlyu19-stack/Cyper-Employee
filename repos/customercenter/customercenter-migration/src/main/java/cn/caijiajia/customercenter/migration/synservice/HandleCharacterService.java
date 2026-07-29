package cn.caijiajia.customercenter.migration.synservice;

import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.personas.po.UserContactInfo;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户信息过滤服务
 *
 * @author 付晓飞
 * @date 2024/9/2 下午5:11
 */
@Component
public class HandleCharacterService {

    @Resource
    private MigrationConfigs configs;

    /**
     * 过滤客户联系人信息
     * @param userContactInfo   客户联系人信息
     */
    public void filterUserContactInfo(UserContactInfo userContactInfo){
        userContactInfo.setContactNameFst(this.filter(userContactInfo.getContactNameFst(),"name"));
        userContactInfo.setContactNameSec(this.filter(userContactInfo.getContactNameSec(),"name"));
        userContactInfo.setContactNameThd(this.filter(userContactInfo.getContactNameThd(),"name"));
        userContactInfo.setContactNameFor(this.filter(userContactInfo.getContactNameFor(),"name"));
    }

    /**
     * 过滤客户申请信息
     * @param userApplyInfo 客户申请信息
     */
    public void filterUserApplyInfo(UserApplyInfoResp userApplyInfo){
        userApplyInfo.setNameFiltered(this.filter(userApplyInfo.getName(),"name"));
        userApplyInfo.setCommonNameFiltered(this.filter(userApplyInfo.getCommonName(),"name"));
        userApplyInfo.setCloseNameFiltered(this.filter(userApplyInfo.getCloseName(),"name"));
        userApplyInfo.setCompanyNameFiltered(this.filter(userApplyInfo.getCompanyName(),"name"));
        userApplyInfo.setAddressFiltered(this.filter(userApplyInfo.getAddress(),"address"));
        userApplyInfo.setIdentAddressFiltered(this.filter(userApplyInfo.getIdentAddress(),"address"));
        userApplyInfo.setResidence(this.filter(userApplyInfo.getResidence(),"address"));
        userApplyInfo.setResidentialDetailAddress(this.filter(userApplyInfo.getResidentialDetailAddress(),"address"));
        userApplyInfo.setCommonName(userApplyInfo.getCommonNameFiltered());
        userApplyInfo.setCloseName(userApplyInfo.getCloseNameFiltered());
        userApplyInfo.setCompanyName(userApplyInfo.getCompanyNameFiltered());
        userApplyInfo.setAddress(userApplyInfo.getAddressFiltered());
        userApplyInfo.setIdentAddress(userApplyInfo.getIdentAddressFiltered());
    }

    /**
     * 过滤客户申请信息
     * @param info 客户申请信息
     * @param type 类型
     * @return  过滤后的信息
     */
    public String filter(String info, String type) {
        if (org.apache.commons.lang3.StringUtils.isBlank(info)
                || CollectionUtils.isEmpty(configs.getCodePointList())
                || CollectionUtils.isEmpty(configs.getCodePointList().get(type))) {
            return info;
        }
        StringBuilder sb = new StringBuilder();
        for (int index = 0; index < info.length(); index++) {
            if (isNoneEmojiCharacter(info.charAt(index),configs.getCodePointList().get(type))) {
                sb.append(info.charAt(index));
            }
        }
        String outInfo = sb.toString();
        if(org.apache.commons.lang3.StringUtils.isNotBlank(outInfo)){
            return outInfo;
        }else{
            return "未知";
        }
    }

    /**
     * 判断是否为非表情字符
     * @param character 字符
     * @param list      字符集合
     * @return  true：非表情字符，false：表情字符
     */
    private boolean isNoneEmojiCharacter(char character, List<String> list) {
        String toHexString = Integer.toHexString(character);
        //int codePoint = Integer.valueOf(toHexString, 16);
        int codePoint = Integer.parseInt(toHexString, 16);
        for (String code : list) {
            String[] split = code.split(",");
            if (split.length == 1 && Integer.parseInt(split[0], 16) == codePoint) {
                return true;
            } else if (split.length == 2
                    && (codePoint >= Integer.parseInt(split[0], 16)) && codePoint <= Integer.parseInt(split[1], 16)) {
                return true;
            }
        }
        return false;
    }

}