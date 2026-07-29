package cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp;

import cn.caijiajia.hbloandeal.bo.EnjoyPayAppCardConfig;
import cn.caijiajia.hbloandeal.common.bo.AnnouncementBo;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppNewHomePageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.ClientFaceFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Slf4j
@Service
public class EnjoyPayMainPageService {

    @Autowired
    private Configs configs;

    @Autowired
    private ClientFaceFeignClient clientFaceFeignClient;

    @Autowired
    private EnjoyPayMainPageSupportService supportService;

    /**
     * 还享花APP 2.0首页，组装页面信息
     *      - 关于还享花，我想的都是DD
     */
    public EnjoyPayAppNewHomePageInfo getEnjoyPayAppMainPage(String uid){

        EnjoyPayAppNewHomePageInfo homePageInfo = EnjoyPayAppNewHomePageInfo.builder().build();

        EnjoyPayAppCardConfig config = configs.getEnjoyPayAppCardConfig();

        //头部和尾部信息
        homePageInfo.setTitlePictureUrl(config.getTitlePictureUrl());
        homePageInfo.setSubtitle(config.getSubTitle());
        homePageInfo.setBottomCopy(config.getBottomCopy());
        homePageInfo.setBottomCopySub(config.getBottomCopySub());

        //埋点
        homePageInfo.setTrackName(supportService.buildTrackName(uid));

        //想借就借主卡片
        homePageInfo = supportService.buildLendCard(uid,homePageInfo,config);

        //想花就花卡片
        homePageInfo = supportService.buildEnjoyPayCard(uid,homePageInfo,config);

        //精选贷款卡片
        homePageInfo = supportService.buildInnovateLendInfo(uid,homePageInfo,config);

        //我的账单卡片
        homePageInfo = supportService.buildMyBillInfo(uid,homePageInfo);

        //我的页面：商城信息
        homePageInfo = supportService.buildShoppingMallInfo(uid,homePageInfo,config);
        
        return homePageInfo;
    }

    /**
     * 还享花APP 2.0 - 公告栏
     *      - 有人路过那里，回来告诉我
     */
    public Map<String, Object> getAnnouncements(String uid,String type){
        //调用原公告
        Map<String, Object> baseResult = clientFaceFeignClient.getAnnouncements(type);
        //获取用户状态
        List<String> statusList = supportService.getUserStatusForAnnouncement(uid);
        statusList = statusList.stream().distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(statusList)){
            return baseResult;
        }
        Map<String,AnnouncementBo> announcementsConfig = configs.getEnjoyPayAppAnnouncementsConfig();
        List<AnnouncementBo> baseList = (List<AnnouncementBo>) baseResult.get("announcements");
        //颜色的优先级,优先取第一颜色
        Map<String,String> colorLevelMap = configs.getEnjoyPayAppAnnouncementsColorLevelConfig();
        String firstLevel = colorLevelMap.get("firstLevel");
        String secondLevel = colorLevelMap.get("secondLevel");
        boolean firstLevelFlag = false;
        for(String status : statusList){
            AnnouncementBo announcementBo = announcementsConfig.get(status);
            if (null != announcementBo){
                if (firstLevel.equals(announcementBo.getColor())){
                    firstLevelFlag = true;
                }
               baseList.add(announcementBo);
           }
        }
        if (firstLevelFlag){
            baseResult.put("colorType",firstLevel);
        }else {
            baseResult.put("colorType",secondLevel);
        }
        baseResult.put("announcements",baseList);
        return baseResult;
    }
}
