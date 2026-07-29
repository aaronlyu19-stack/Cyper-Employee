package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.configs.UserOccupationBo;
import cn.caijiajia.hbloandeal.common.bo.UserProfessionVo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.common.UserProfessionBo;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.service.lend.UserOccupationService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Auther: zhaoyakun
 * @Date: 2019-05-05
 * @Description:
 */
@Service
public class UserProfessionConfigService {

    @Autowired
    private Configs configs;

    @Autowired
    private UserOccupationService userOccupationService;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Resource
    private LendUpgradeConfigs lendUpgradeConfigs;


    /**
     * 获取用户职业信息
     * <p>
     * 此方法作为代理方法，用于统计执行耗时等切面信息
     *
     * @param req           试用方案V2的请求对象，包含了获取用户职业信息所需的详细数据
     * @param uid           用户ID，用于标识用户
     * @param assetBank     资产银行代码，表示用户资产所在银行
     * @param bizType       业务类型，表示请求业务的类型
     * @param loanLifeToken 贷款生活令牌，用于验证用户身份
     * @return 返回一个 UserProfessionBo 对象，包含了用户的 profession 信息
     */
    @CostTimeAopSlice
    public UserProfessionBo proxyCostLendOccupation(TrialSchemeV2Req req, String uid, String assetBank, String bizType, String loanLifeToken) {
        return obtainUserOccupationBo(uid, assetBank, bizType, loanLifeToken);
    }


    /**
     * 根据用户ID获取用户职业信息列表
     * 如果无法从Customer服务获取用户职业信息或信息为空，则返回默认的职业信息列表
     * 默认职业信息列表是根据系统配置随机选择一个职业代码，并将其标记为默认选中
     *
     * @param uid 用户ID，用于查询用户职业信息
     * @return 用户职业信息列表，包含职业代码、职业描述等信息
     */
    public List<UserProfessionVo> occupationList(String uid) {
        // 调用Customer服务查询用户主要信息
        String occupationDesc = userOccupationService.queryOccupation(uid);
        List<UserProfessionVo> userProfessionVos = Lists.newArrayList();
        // 如果响应数据为空或数据中的职业代码为空，则从系统配置中获取用户职业信息
        if (StringUtil.isNullOrEmpty(occupationDesc)) {
            // 从系统配置中获取用户职业信息
            List<UserOccupationBo> occupationBoList = lendUpgradeConfigs.getUserOccupationOptimizeConfig();
            // 获取默认选择code
            List<String> defaultCodes = configs.getOccupationRandomDefaultCode();
            String defaultCode = defaultCodes.get((int) (Math.random() * defaultCodes.size()));
            // 遍历职业信息列表，构造用户职业信息对象
            for (UserOccupationBo bo : occupationBoList) {
                Map<String, String> keyMap = new HashMap<>();
                UserProfessionVo userProfessionVo = new UserProfessionVo();
                keyMap.put(bo.getOccupationCode(), bo.getOccupationDesc());
                userProfessionVo.setKey(keyMap);
                userProfessionVo.setLabel(bo.getOccupationDesc());
                userProfessionVo.setOccupationCode(bo.getOccupationCode());
                // 如果当前职业代码与默认职业代码相同，则标记为选中
                userProfessionVo.setSelected(defaultCode.equals(bo.getOccupationCode()));
                userProfessionVos.add(userProfessionVo);
            }
        }
        return userProfessionVos;
    }

    /**
     * 获取用户职业信息
     *
     * @param assetBank
     * @param bizType
     * @return
     */
    public UserProfessionBo obtainUserOccupationBo(String uid, String assetBank, String bizType, String loanLifeToken) {
        List<UserProfessionVo> list;
        if (1 == lendUpgradeConfigs.getOccupationOptimizeGrayConfig()){
            list = occupationList(uid);
        }else {
            list = getUserOccupationByAssetBank(uid, assetBank);
        }

        if (CollectionUtils.isNotEmpty(list)) {
            hbloandealLoanMapService.supplementOccupationTrack(uid, loanLifeToken);
            LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());
            return UserProfessionBo.builder()
                    .userProfessionKey(lendV2PageBo.getUserProfessionKey())
                    .userProfessionNotice(lendV2PageBo.getUserProfessionNotice())
                    .userProfessionList(list)
                    .build();
        }
        return null;
    }

    /**
     * 查询职业信息
     *
     * @param uid
     * @param assetBank
     * @return
     */
    public List<UserProfessionVo> getUserOccupationByAssetBank(String uid, String assetBank) {
        if (MapUtils.isEmpty(configs.getUserOccupationConfig())) {
            return null;
        }

        List<UserOccupationBo> userOccupationBoList = configs.getUserOccupationConfig().get(assetBank);
        if (CollectionUtils.isEmpty(userOccupationBoList)) {
            return null;
        }
        String userOccupation = userOccupationService.getUserOccupation(uid);
        if (StringUtils.isNotEmpty(userOccupation) && userOccupationBoList.stream().anyMatch(userOccupationBo -> userOccupation.equals(userOccupationBo.getOccupationCode()))) {
            return null;
        }
        ArrayList<UserProfessionVo> userProfessionVos = new ArrayList<>();
        /**借款3.0- 新加默认职业选择*/
        if(configs.getLendV3Gray() ==1){
            List<String> defaultCodes = configs.getOccupationRandomDefaultCode();
            String defaultCode = defaultCodes.get((int)(Math.random()*defaultCodes.size()));
            for (UserOccupationBo userOccupationBo : userOccupationBoList) {
                Map<String, String> keyMap = new HashMap<>();
                UserProfessionVo userProfessionVo = new UserProfessionVo();
                keyMap.put(assetBank, userOccupationBo.getOccupationDesc());
                userProfessionVo.setKey(keyMap);
                userProfessionVo.setLabel(userOccupationBo.getOccupationDesc());
                userProfessionVo.setOccupationCode(userOccupationBo.getOccupationCode());
                userProfessionVo.setSelected(defaultCode.equals(userOccupationBo.getOccupationCode()));
                userProfessionVos.add(userProfessionVo);
            }
        }else {
            for (UserOccupationBo userOccupationBo : userOccupationBoList) {
                Map<String, String> keyMap = new HashMap<>();
                UserProfessionVo userProfessionVo = new UserProfessionVo();
                keyMap.put(assetBank, userOccupationBo.getOccupationDesc());
                userProfessionVo.setKey(keyMap);
                userProfessionVo.setLabel(userOccupationBo.getOccupationDesc());
                userProfessionVo.setOccupationCode(userOccupationBo.getOccupationCode());
                userProfessionVos.add(userProfessionVo);
            }
        }
        return userProfessionVos;
    }
}
