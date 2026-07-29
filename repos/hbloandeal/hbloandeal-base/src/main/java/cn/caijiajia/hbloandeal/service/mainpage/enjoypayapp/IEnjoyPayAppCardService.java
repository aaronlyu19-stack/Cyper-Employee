package cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp;

import cn.caijiajia.hbloandeal.common.bo.NoTrialInfo;
import cn.caijiajia.hbloandeal.common.bo.PastTrialInfo;

public interface IEnjoyPayAppCardService {

    /** 还享花app过审卡片*/
   PastTrialInfo pastTrialCard(String uid);

    /** 还享花app未过审卡片*/
   NoTrialInfo noTrialCard(String userStatus);

}
