package cn.caijiajia.user.utils;

import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.form.*;
import org.springframework.stereotype.Service;

/**
 * @author : zds
 * @date : 2023/7/26 下午 3:09
 */
@Service
public class ConvertUtils {
	public App convert(App input) {
	    App app = new App();
	    app.setCjjId(input.getCjjId());
	    app.setInnerAppVersion(input.getInnerAppVersion());
	    app.setOsName(input.getOsName());
	    app.setAppName(input.getAppName());
	    app.setTdId(input.getTdId());
	    app.setDeviceToken(input.getDeviceToken());
	    app.setPushProvider(input.getPushProvider());
	    app.setCreatedAt(input.getCreatedAt());
	    app.setUpdatedAt(input.getUpdatedAt());
	    app.setIdfaUUID(input.getIdfaUUID());
	    app.setImei(input.getImei());
	    app.setOaid(input.getOaid());
	    return app;
	}

	public AppAction convert(AppAction input) {
	    AppAction appAction = new AppAction();
	    appAction.setCjjId(input.getCjjId());
	    appAction.setAction(input.getAction());
	    appAction.setData(input.getData());
	    appAction.setRetriesToday(input.getRetriesToday());
	    appAction.setLastActAt(input.getLastActAt());
	    return appAction;
	}

	public AppChannel convert(AppChannel input) {
	    AppChannel appChannel = new AppChannel();
	    appChannel.setId(input.getId());
	    appChannel.setTdid(input.getTdid());
	    appChannel.setAppName(input.getAppName());
	    appChannel.setSpreadUrl(input.getSpreadUrl());
	    appChannel.setSpreadName(input.getSpreadName());
	    appChannel.setChannelPackageId(input.getChannelPackageId());
	    appChannel.setActivatedAt(input.getActivatedAt());
	    appChannel.setClickTime(input.getClickTime());
	    appChannel.setCreatedAt(input.getCreatedAt());
	    return appChannel;
	}

	public LongSession convert(LongSession input) {
	    LongSession longSession = new LongSession();
	    longSession.setId(input.getId());
	    longSession.setUid(input.getUid());
	    longSession.setAppName(input.getAppName());
	    longSession.setSessionId(input.getSessionId());
	    longSession.setPreSessionId(input.getPreSessionId());
	    longSession.setDeviceId(input.getDeviceId());
	    longSession.setCreatedAt(input.getCreatedAt());
	    longSession.setUpdatedAt(input.getUpdatedAt());
	    return longSession;
	}

	public PushMessage convert(PushMessage input) {
	    PushMessage pushMessage = new PushMessage();
	    pushMessage.setAppName(input.getAppName());
	    pushMessage.setMsgTitle(input.getMsgTitle());
	    pushMessage.setContent(input.getContent());
	    pushMessage.setItemMeta(input.getItemMeta());
	    pushMessage.setType(input.getType());
	    pushMessage.setUid(input.getUid());
	    pushMessage.setViewUrl(input.getViewUrl());
	    pushMessage.setJumpUrl(input.getJumpUrl());
	    pushMessage.setUids(input.getUids());
	    pushMessage.setMobiles(input.getMobiles());
	    return pushMessage;
	}

	public Session convert(Session input) {
	    Session session = new Session();
	    session.setSessionId(input.getSessionId());
	    session.setUid(input.getUid());
	    session.setAppName(input.getAppName());
	    session.setDeviceId(input.getDeviceId());
	    session.setCreatedAt(input.getCreatedAt());
	    session.setUpdatedAt(input.getUpdatedAt());
	    return session;
	}

	public User convert(User input) {
	    User user = new User();
	    user.setStatus(input.getStatus());
	    user.setNickname(input.getNickname());
	    user.setGender(input.getGender());
	    user.setProvince(input.getProvince());
	    user.setCity(input.getCity());
	    user.setAvatar(input.getAvatar());
	    user.setSignature(input.getSignature());
	    user.setUid(input.getUid());
	    user.setMobile(input.getMobile());
	    user.setCreatedAt(input.getCreatedAt());
	    user.setUpdatedAt(input.getUpdatedAt());
	    user.setFromAppName(input.getFromAppName());
	    user.setReferer(input.getReferer());
	    user.setFirstCjjId(input.getFirstCjjId());
	    user.setBrPaySetFlag(input.getBrPaySetFlag());
	    user.setEmail(input.getEmail());
	    return user;
	}

	public UserAuthorizedDevice convert(UserAuthorizedDevice input) {
	    UserAuthorizedDevice userAuthorizedDevice = new UserAuthorizedDevice();
	    userAuthorizedDevice.setId(input.getId());
	    userAuthorizedDevice.setCjjId(input.getCjjId());
	    userAuthorizedDevice.setOsName(input.getOsName());
	    userAuthorizedDevice.setImei(input.getImei());
	    userAuthorizedDevice.setIdfaUuid(input.getIdfaUuid());
	    userAuthorizedDevice.setUid(input.getUid());
	    userAuthorizedDevice.setDeviceModel(input.getDeviceModel());
	    userAuthorizedDevice.setDeviceName(input.getDeviceName());
	    return userAuthorizedDevice;
	}

	public UserChannel convert(UserChannel input) {
	    UserChannel userChannel = new UserChannel();
	    userChannel.setUid(input.getUid());
	    userChannel.setMobile(input.getMobile());
	    userChannel.setFromAppName(input.getFromAppName());
	    userChannel.setChannel(input.getChannel());
	    userChannel.setCreatedAt(input.getCreatedAt());
	    return userChannel;
	}

	public UserClosedListHistory convert(UserClosedListHistory input) {
	    UserClosedListHistory userClosedListHistory = new UserClosedListHistory();
	    userClosedListHistory.setUid(input.getUid());
	    userClosedListHistory.setMobile(input.getMobile());
	    userClosedListHistory.setStatus(input.getStatus());
	    userClosedListHistory.setCreatedAt(input.getCreatedAt());
	    userClosedListHistory.setUpdatedAt(input.getUpdatedAt());
	    return userClosedListHistory;
	}

	public UserEventLog convert(UserEventLog input) {
	    UserEventLog userEventLog = new UserEventLog();
	    userEventLog.setId(input.getId());
	    userEventLog.setUid(input.getUid());
	    userEventLog.setMobile(input.getMobile());
	    userEventLog.setEvent(input.getEvent());
	    userEventLog.setEventInfo(input.getEventInfo());
	    userEventLog.setEventAt(input.getEventAt());
	    userEventLog.setCreatedAt(input.getCreatedAt());
	    userEventLog.setUpdatedAt(input.getUpdatedAt());
	    return userEventLog;
	}

	public UserFirstLoginRecord convert(UserFirstLoginRecord input) {
	    UserFirstLoginRecord userFirstLoginRecord = new UserFirstLoginRecord();
	    userFirstLoginRecord.setId(input.getId());
	    userFirstLoginRecord.setUid(input.getUid());
	    userFirstLoginRecord.setFirstCjjId(input.getFirstCjjId());
	    userFirstLoginRecord.setAppName(input.getAppName());
	    userFirstLoginRecord.setInnerAppVersion(input.getInnerAppVersion());
	    userFirstLoginRecord.setOsName(input.getOsName());
	    userFirstLoginRecord.setProvince(input.getProvince());
	    userFirstLoginRecord.setCity(input.getCity());
	    userFirstLoginRecord.setChannel(input.getChannel());
	    userFirstLoginRecord.setBrand(input.getBrand());
	    userFirstLoginRecord.setFirstLoginAt(input.getFirstLoginAt());
	    userFirstLoginRecord.setCreatedAt(input.getCreatedAt());
	    userFirstLoginRecord.setUpdatedAt(input.getUpdatedAt());
	    userFirstLoginRecord.setIsolationType(input.getIsolationType());
	    userFirstLoginRecord.setLoginType(input.getLoginType());
	    return userFirstLoginRecord;
	}

	public UserFirstTemp convert(UserFirstTemp input) {
	    UserFirstTemp userFirstTemp = new UserFirstTemp();
	    userFirstTemp.setUid(input.getUid());
	    userFirstTemp.setProvince(input.getProvince());
	    userFirstTemp.setCity(input.getCity());
	    userFirstTemp.setFromAppName(input.getFromAppName());
	    userFirstTemp.setFirstCjjId(input.getFirstCjjId());
	    userFirstTemp.setStatus(input.getStatus());
	    userFirstTemp.setCreatedAt(input.getCreatedAt());
	    userFirstTemp.setUpdatedAt(input.getUpdatedAt());
	    return userFirstTemp;
	}

	public UserLockRegister convert(UserLockRegister input) {
	    UserLockRegister userLockRegister = new UserLockRegister();
	    userLockRegister.setId(input.getId());
	    userLockRegister.setUid(input.getUid());
	    userLockRegister.setMobile(input.getMobile());
	    userLockRegister.setLockStatus(input.getLockStatus());
	    userLockRegister.setUpdatedAt(input.getUpdatedAt());
	    userLockRegister.setCreatedAt(input.getCreatedAt());
	    return userLockRegister;
	}

	public UserLockRegisterExample convert(UserLockRegisterExample input) {
	    UserLockRegisterExample userLockRegisterExample = new UserLockRegisterExample();
	    userLockRegisterExample.setOrderByClause(input.getOrderByClause());
	    userLockRegisterExample.setDistinct(input.isDistinct());
	    return userLockRegisterExample;
	}

	public UserLoginRecord convert(UserLoginRecord input) {
	    UserLoginRecord userLoginRecord = new UserLoginRecord();
	    userLoginRecord.setId(input.getId());
	    userLoginRecord.setUid(input.getUid());
	    userLoginRecord.setMobile(input.getMobile());
	    userLoginRecord.setCjjId(input.getCjjId());
	    userLoginRecord.setAppName(input.getAppName());
	    userLoginRecord.setSessionId(input.getSessionId());
	    userLoginRecord.setOsName(input.getOsName());
	    userLoginRecord.setImei(input.getImei());
	    userLoginRecord.setIdfaUuid(input.getIdfaUuid());
	    userLoginRecord.setCreatedAt(input.getCreatedAt());
	    return userLoginRecord;
	}

	public UserLoginRecordFirstTemp convert(UserLoginRecordFirstTemp input) {
	    UserLoginRecordFirstTemp userLoginRecordFirstTemp = new UserLoginRecordFirstTemp();
	    userLoginRecordFirstTemp.setId(input.getId());
	    userLoginRecordFirstTemp.setUid(input.getUid());
	    userLoginRecordFirstTemp.setCjjId(input.getCjjId());
	    userLoginRecordFirstTemp.setAppName(input.getAppName());
	    userLoginRecordFirstTemp.setOsName(input.getOsName());
	    userLoginRecordFirstTemp.setImei(input.getImei());
	    userLoginRecordFirstTemp.setCreatedAt(input.getCreatedAt());
	    userLoginRecordFirstTemp.setUpdatedAt(input.getUpdatedAt());
	    return userLoginRecordFirstTemp;
	}

	public UserPendingMessage convert(UserPendingMessage input) {
	    UserPendingMessage userPendingMessage = new UserPendingMessage();
	    userPendingMessage.setId(input.getId());
	    userPendingMessage.setUid(input.getUid());
	    userPendingMessage.setAppName(input.getAppName());
	    userPendingMessage.setContent(input.getContent());
	    userPendingMessage.setMsgTitle(input.getMsgTitle());
	    userPendingMessage.setType(input.getType());
	    userPendingMessage.setJumpUrl(input.getJumpUrl());
	    userPendingMessage.setViewUrl(input.getViewUrl());
	    userPendingMessage.setItemMeta(input.getItemMeta());
	    userPendingMessage.setCreatedAt(input.getCreatedAt());
	    userPendingMessage.setCreatedBy(input.getCreatedBy());
	    userPendingMessage.setUpdatedAt(input.getUpdatedAt());
	    userPendingMessage.setUpdatedBy(input.getUpdatedBy());
	    return userPendingMessage;
	}

	public UserTemp1 convert(UserTemp1 input) {
	    UserTemp1 userTemp1 = new UserTemp1();
	    userTemp1.setUid(input.getUid());
	    userTemp1.setAvatar(input.getAvatar());
	    userTemp1.setStatus(input.getStatus());
	    userTemp1.setCreatedAt(input.getCreatedAt());
	    userTemp1.setUpdatedAt(input.getUpdatedAt());
	    return userTemp1;
	}

	public UserTmp convert(UserTmp input) {
	    UserTmp userTmp = new UserTmp();
	    userTmp.setUid(input.getUid());
	    userTmp.setMobile(input.getMobile());
	    userTmp.setNickname(input.getNickname());
	    userTmp.setGender(input.getGender());
	    userTmp.setCreatedAt(input.getCreatedAt());
	    userTmp.setUpdatedAt(input.getUpdatedAt());
	    userTmp.setFromAppName(input.getFromAppName());
	    return userTmp;
	}

	public UserWechatDataDetail convert(UserWechatDataDetail input) {
	    UserWechatDataDetail userWechatDataDetail = new UserWechatDataDetail();
	    userWechatDataDetail.setId(input.getId());
	    userWechatDataDetail.setBatchNo(input.getBatchNo());
	    userWechatDataDetail.setUid(input.getUid());
	    userWechatDataDetail.setOpenid(input.getOpenid());
	    userWechatDataDetail.setStatus(input.getStatus());
	    userWechatDataDetail.setBindStatus(input.getBindStatus());
	    userWechatDataDetail.setCreatedAt(input.getCreatedAt());
	    userWechatDataDetail.setUpdatedAt(input.getUpdatedAt());
	    return userWechatDataDetail;
	}

	public UserWechatDataLog convert(UserWechatDataLog input) {
	    UserWechatDataLog userWechatDataLog = new UserWechatDataLog();
	    userWechatDataLog.setId(input.getId());
	    userWechatDataLog.setBatchNo(input.getBatchNo());
	    userWechatDataLog.setAuditStatus(input.getAuditStatus());
	    userWechatDataLog.setType(input.getType());
	    userWechatDataLog.setTotalNum(input.getTotalNum());
	    userWechatDataLog.setSuccessNum(input.getSuccessNum());
	    userWechatDataLog.setFailNum(input.getFailNum());
	    userWechatDataLog.setCreatedAt(input.getCreatedAt());
	    userWechatDataLog.setUpdatedAt(input.getUpdatedAt());
	    userWechatDataLog.setOperator(input.getOperator());
	    userWechatDataLog.setReviewer(input.getReviewer());
	    userWechatDataLog.setUserData(input.getUserData());
	    return userWechatDataLog;
	}

	public UserWeixinInfo convert(UserWeixinInfo input) {
	    UserWeixinInfo userWeixinInfo = new UserWeixinInfo();
	    userWeixinInfo.setId(input.getId());
	    userWeixinInfo.setOpenId(input.getOpenId());
	    userWeixinInfo.setUnionId(input.getUnionId());
	    userWeixinInfo.setUid(input.getUid());
	    userWeixinInfo.setUserInfo(input.getUserInfo());
	    userWeixinInfo.setCreatedAt(input.getCreatedAt());
	    userWeixinInfo.setUpdatedAt(input.getUpdatedAt());
	    userWeixinInfo.setBindAt(input.getBindAt());
	    userWeixinInfo.setBindStatus(input.getBindStatus());
	    return userWeixinInfo;
	}

	public WeixinUser convert(WeixinUser input) {
	    WeixinUser weixinUser = new WeixinUser();
	    weixinUser.setId(input.getId());
	    weixinUser.setOpenId(input.getOpenId());
	    weixinUser.setUnionId(input.getUnionId());
	    weixinUser.setBindFrom(input.getBindFrom());
	    weixinUser.setUid(input.getUid());
	    weixinUser.setNickname(input.getNickname());
	    weixinUser.setUserInfo(input.getUserInfo());
	    weixinUser.setCreatedAt(input.getCreatedAt());
	    weixinUser.setUpdatedAt(input.getUpdatedAt());
	    weixinUser.setStatus(input.getStatus());
	    weixinUser.setFirstFollowAt(input.getFirstFollowAt());
	    weixinUser.setLastUnfollowAt(input.getLastUnfollowAt());
	    weixinUser.setBindAt(input.getBindAt());
	    weixinUser.setBindStatus(input.getBindStatus());
	    return weixinUser;
	}


	public AppBasic convert(AppBasic input) {
	    AppBasic appBasic = new AppBasic();
	    appBasic.setCjjId(input.getCjjId());
	    appBasic.setTdId(input.getTdId());
	    return appBasic;
	}

	public AuthorizeDeviceForm convert(AuthorizeDeviceForm input) {
	    AuthorizeDeviceForm authorizeDeviceForm = new AuthorizeDeviceForm();
	    authorizeDeviceForm.setMobile(input.getMobile());
	    authorizeDeviceForm.setDeviceInfo(input.getDeviceInfo());
	    return authorizeDeviceForm;

	}

	public BindWeixinForm convert(BindWeixinForm input) {
	    BindWeixinForm bindWeixinForm = new BindWeixinForm();
	    bindWeixinForm.setC(input.getC());
	    bindWeixinForm.setAppId(input.getAppId());
	    bindWeixinForm.setOpenId(input.getOpenId());
	    bindWeixinForm.setToken(input.getToken());
	    bindWeixinForm.setUnionId(input.getUnionId());
	    return bindWeixinForm;
	}

	public CipherTextForm convert(CipherTextForm input) {
	    CipherTextForm cipherTextForm = new CipherTextForm();
	    cipherTextForm.setC(input.getC());
	    cipherTextForm.setToken(input.getToken());
	    cipherTextForm.setDeviceInfo(input.getDeviceInfo());
	    cipherTextForm.setUid(input.getUid());
	    cipherTextForm.setCjjId(input.getCjjId());
	    cipherTextForm.setTdId(input.getTdId());
	    return cipherTextForm;
	}

	public ExAccountForm convert(ExAccountForm input) {
	    ExAccountForm exAccountForm = new ExAccountForm();
	    exAccountForm.setFrom(input.getFrom());
	    exAccountForm.setOpenId(input.getOpenId());
	    exAccountForm.setUserInfo(input.getUserInfo());
	    exAccountForm.setDeviceInfo(input.getDeviceInfo());
	    exAccountForm.setUid(input.getUid());
	    exAccountForm.setCjjId(input.getCjjId());
	    exAccountForm.setTdId(input.getTdId());
	    return exAccountForm;

	}

	public OpenLoginForm convert(OpenLoginForm input) {
	    OpenLoginForm openLoginForm = new OpenLoginForm();
	    openLoginForm.setMobile(input.getMobile());
	    return openLoginForm;
	}

	public PendingMessageForm convert(PendingMessageForm input) {
	    PendingMessageForm pendingMessageForm = new PendingMessageForm();
	    pendingMessageForm.setAppName(input.getAppName());
	    pendingMessageForm.setUid(input.getUid());
	    pendingMessageForm.setContent(input.getContent());
	    pendingMessageForm.setMsgTitle(input.getMsgTitle());
	    pendingMessageForm.setType(input.getType());
	    pendingMessageForm.setJumpUrl(input.getJumpUrl());
	    pendingMessageForm.setViewUrl(input.getViewUrl());
	    pendingMessageForm.setItemMeta(input.getItemMeta());
	    return pendingMessageForm;

	}

	public PushMessageForm convert(PushMessageForm input) {
	    PushMessageForm pushMessageForm = new PushMessageForm();
	    pushMessageForm.setAppName(input.getAppName());
	    pushMessageForm.setMsgTitle(input.getMsgTitle());
	    pushMessageForm.setContent(input.getContent());
	    pushMessageForm.setItemMeta(input.getItemMeta());
	    pushMessageForm.setType(input.getType());
	    pushMessageForm.setMobile(input.getMobile());
	    pushMessageForm.setUid(input.getUid());
	    pushMessageForm.setViewUrl(input.getViewUrl());
	    pushMessageForm.setJumpUrl(input.getJumpUrl());
	    pushMessageForm.setUids(input.getUids());
	    pushMessageForm.setMobiles(input.getMobiles());
	    return pushMessageForm;

	}

	public SaveAppForm convert(SaveAppForm input) {
	    SaveAppForm saveAppForm = new SaveAppForm();
	    saveAppForm.setAndroidId(input.getAndroidId());
	    saveAppForm.setInnerAppVersion(input.getInnerAppVersion());
	    saveAppForm.setOsName(input.getOsName());
	    saveAppForm.setPushProvider(input.getPushProvider());
	    saveAppForm.setDeviceToken(input.getDeviceToken());
	    saveAppForm.setIdfaUUID(input.getIdfaUUID());
	    saveAppForm.setImei(input.getImei());
	    saveAppForm.setBuiltInChannel(input.getBuiltInChannel());
	    saveAppForm.setOaid(input.getOaid());
	    saveAppForm.setCjjId(input.getCjjId());
	    saveAppForm.setTdId(input.getTdId());
	    return saveAppForm;

	}

	public TransPasswordForm convert(TransPasswordForm input) {
	    TransPasswordForm transPasswordForm = new TransPasswordForm();
	    transPasswordForm.setSkVersion(input.getSkVersion());
	    transPasswordForm.setUid(input.getUid());
	    transPasswordForm.setCipherTransPwd(input.getCipherTransPwd());
	    return transPasswordForm;
	}

	public TrustedLoginForm convert(TrustedLoginForm input) {
	    TrustedLoginForm trustedLoginForm = new TrustedLoginForm();
	    trustedLoginForm.setMobile(input.getMobile());
	    trustedLoginForm.setTrustToken(input.getTrustToken());
	    trustedLoginForm.setDeviceInfo(input.getDeviceInfo());
	    return trustedLoginForm;
	}

	public UidForm convert(UidForm input) {
	    UidForm uidForm = new UidForm();
	    uidForm.setUid(input.getUid());
	    uidForm.setCjjId(input.getCjjId());
	    uidForm.setTdId(input.getTdId());
	    return uidForm;

	}

	public UnbindExAccountForm convert(UnbindExAccountForm input) {
	    UnbindExAccountForm unbindExAccountForm = new UnbindExAccountForm();
	    unbindExAccountForm.setUserToken(input.getUserToken());
	    unbindExAccountForm.setFrom(input.getFrom());
	    unbindExAccountForm.setOpenId(input.getOpenId());
	    unbindExAccountForm.setUserInfo(input.getUserInfo());
	    unbindExAccountForm.setDeviceInfo(input.getDeviceInfo());
	    unbindExAccountForm.setUid(input.getUid());
	    unbindExAccountForm.setCjjId(input.getCjjId());
	    unbindExAccountForm.setTdId(input.getTdId());
	    return unbindExAccountForm;

	}

	public UserProfileForm convert(UserProfileForm input) {
	    UserProfileForm userProfileForm = new UserProfileForm();
	    userProfileForm.setBiometricType(input.getBiometricType());
	    userProfileForm.setNickname(input.getNickname());
	    userProfileForm.setSignature(input.getSignature());
	    userProfileForm.setAvatar(input.getAvatar());
	    userProfileForm.setBrPaySetFlag(input.getBrPaySetFlag());
	    userProfileForm.setEmail(input.getEmail());
	    userProfileForm.setUid(input.getUid());
	    userProfileForm.setCjjId(input.getCjjId());
	    userProfileForm.setTdId(input.getTdId());
	    return userProfileForm;

	}

	public WeixinLoginAndBindForm convert(WeixinLoginAndBindForm input) {
	    WeixinLoginAndBindForm weixinLoginAndBindForm = new WeixinLoginAndBindForm();
	    weixinLoginAndBindForm.setMobile(input.getMobile());
	    weixinLoginAndBindForm.setCipherLoginPwd(input.getCipherLoginPwd());
	    weixinLoginAndBindForm.setSkVersion(input.getSkVersion());
	    weixinLoginAndBindForm.setAppId(input.getAppId());
	    weixinLoginAndBindForm.setOpenId(input.getOpenId());
	    weixinLoginAndBindForm.setUnionId(input.getUnionId());
	    return weixinLoginAndBindForm;

	}

	public WeixinRegisterAndBindForm convert(WeixinRegisterAndBindForm input) {
	    WeixinRegisterAndBindForm weixinRegisterAndBindForm = new WeixinRegisterAndBindForm();
	    weixinRegisterAndBindForm.setMobile(input.getMobile());
	    weixinRegisterAndBindForm.setCipherLoginPwd(input.getCipherLoginPwd());
	    weixinRegisterAndBindForm.setSkVersion(input.getSkVersion());
	    weixinRegisterAndBindForm.setVcode(input.getVcode());
	    weixinRegisterAndBindForm.setSeqNo(input.getSeqNo());
	    weixinRegisterAndBindForm.setAppId(input.getAppId());
	    weixinRegisterAndBindForm.setOpenId(input.getOpenId());
	    weixinRegisterAndBindForm.setUnionId(input.getUnionId());
	    return weixinRegisterAndBindForm;
	}
	public App convert1(App input) {
		App app = new App();
		app.setCjjId(input.getCjjId());
		app.setInnerAppVersion(input.getInnerAppVersion());
		app.setOsName(input.getOsName());
		app.setAppName(input.getAppName());
		app.setTdId(input.getTdId());
		app.setDeviceToken(input.getDeviceToken());
		app.setPushProvider(input.getPushProvider());
		app.setCreatedAt(input.getCreatedAt());
		app.setUpdatedAt(input.getUpdatedAt());
		app.setIdfaUUID(input.getIdfaUUID());
		app.setImei(input.getImei());
		app.setOaid(input.getOaid());
		return app;
	}

	public AppAction convert1(AppAction input) {
		AppAction appAction = new AppAction();
		appAction.setCjjId(input.getCjjId());
		appAction.setAction(input.getAction());
		appAction.setData(input.getData());
		appAction.setRetriesToday(input.getRetriesToday());
		appAction.setLastActAt(input.getLastActAt());
		return appAction;
	}

	public AppChannel convert1(AppChannel input) {
		AppChannel appChannel = new AppChannel();
		appChannel.setId(input.getId());
		appChannel.setTdid(input.getTdid());
		appChannel.setAppName(input.getAppName());
		appChannel.setSpreadUrl(input.getSpreadUrl());
		appChannel.setSpreadName(input.getSpreadName());
		appChannel.setChannelPackageId(input.getChannelPackageId());
		appChannel.setActivatedAt(input.getActivatedAt());
		appChannel.setClickTime(input.getClickTime());
		appChannel.setCreatedAt(input.getCreatedAt());
		return appChannel;
	}

	public LongSession convert1(LongSession input) {
		LongSession longSession = new LongSession();
		longSession.setId(input.getId());
		longSession.setUid(input.getUid());
		longSession.setAppName(input.getAppName());
		longSession.setSessionId(input.getSessionId());
		longSession.setPreSessionId(input.getPreSessionId());
		longSession.setDeviceId(input.getDeviceId());
		longSession.setCreatedAt(input.getCreatedAt());
		longSession.setUpdatedAt(input.getUpdatedAt());
		return longSession;
	}

	public PushMessage convert1(PushMessage input) {
		PushMessage pushMessage = new PushMessage();
		pushMessage.setAppName(input.getAppName());
		pushMessage.setMsgTitle(input.getMsgTitle());
		pushMessage.setContent(input.getContent());
		pushMessage.setItemMeta(input.getItemMeta());
		pushMessage.setType(input.getType());
		pushMessage.setUid(input.getUid());
		pushMessage.setViewUrl(input.getViewUrl());
		pushMessage.setJumpUrl(input.getJumpUrl());
		pushMessage.setUids(input.getUids());
		pushMessage.setMobiles(input.getMobiles());
		return pushMessage;
	}

	public Session convert1(Session input) {
		Session session = new Session();
		session.setSessionId(input.getSessionId());
		session.setUid(input.getUid());
		session.setAppName(input.getAppName());
		session.setDeviceId(input.getDeviceId());
		session.setCreatedAt(input.getCreatedAt());
		session.setUpdatedAt(input.getUpdatedAt());
		return session;
	}

	public User convert1(User input) {
		User user = new User();
		user.setStatus(input.getStatus());
		user.setNickname(input.getNickname());
		user.setGender(input.getGender());
		user.setProvince(input.getProvince());
		user.setCity(input.getCity());
		user.setAvatar(input.getAvatar());
		user.setSignature(input.getSignature());
		user.setUid(input.getUid());
		user.setMobile(input.getMobile());
		user.setCreatedAt(input.getCreatedAt());
		user.setUpdatedAt(input.getUpdatedAt());
		user.setFromAppName(input.getFromAppName());
		user.setReferer(input.getReferer());
		user.setFirstCjjId(input.getFirstCjjId());
		user.setBrPaySetFlag(input.getBrPaySetFlag());
		user.setEmail(input.getEmail());
		return user;
	}

	public UserAuthorizedDevice convert1(UserAuthorizedDevice input) {
		UserAuthorizedDevice userAuthorizedDevice = new UserAuthorizedDevice();
		userAuthorizedDevice.setId(input.getId());
		userAuthorizedDevice.setCjjId(input.getCjjId());
		userAuthorizedDevice.setOsName(input.getOsName());
		userAuthorizedDevice.setImei(input.getImei());
		userAuthorizedDevice.setIdfaUuid(input.getIdfaUuid());
		userAuthorizedDevice.setUid(input.getUid());
		userAuthorizedDevice.setDeviceModel(input.getDeviceModel());
		userAuthorizedDevice.setDeviceName(input.getDeviceName());
		return userAuthorizedDevice;
	}

	public UserChannel convert1(UserChannel input) {
		UserChannel userChannel = new UserChannel();
		userChannel.setUid(input.getUid());
		userChannel.setMobile(input.getMobile());
		userChannel.setFromAppName(input.getFromAppName());
		userChannel.setChannel(input.getChannel());
		userChannel.setCreatedAt(input.getCreatedAt());
		return userChannel;
	}

	public UserClosedListHistory convert1(UserClosedListHistory input) {
		UserClosedListHistory userClosedListHistory = new UserClosedListHistory();
		userClosedListHistory.setUid(input.getUid());
		userClosedListHistory.setMobile(input.getMobile());
		userClosedListHistory.setStatus(input.getStatus());
		userClosedListHistory.setCreatedAt(input.getCreatedAt());
		userClosedListHistory.setUpdatedAt(input.getUpdatedAt());
		return userClosedListHistory;
	}

	public UserEventLog convert1(UserEventLog input) {
		UserEventLog userEventLog = new UserEventLog();
		userEventLog.setId(input.getId());
		userEventLog.setUid(input.getUid());
		userEventLog.setMobile(input.getMobile());
		userEventLog.setEvent(input.getEvent());
		userEventLog.setEventInfo(input.getEventInfo());
		userEventLog.setEventAt(input.getEventAt());
		userEventLog.setCreatedAt(input.getCreatedAt());
		userEventLog.setUpdatedAt(input.getUpdatedAt());
		return userEventLog;
	}

	public UserFirstLoginRecord convert1(UserFirstLoginRecord input) {
		UserFirstLoginRecord userFirstLoginRecord = new UserFirstLoginRecord();
		userFirstLoginRecord.setId(input.getId());
		userFirstLoginRecord.setUid(input.getUid());
		userFirstLoginRecord.setFirstCjjId(input.getFirstCjjId());
		userFirstLoginRecord.setAppName(input.getAppName());
		userFirstLoginRecord.setInnerAppVersion(input.getInnerAppVersion());
		userFirstLoginRecord.setOsName(input.getOsName());
		userFirstLoginRecord.setProvince(input.getProvince());
		userFirstLoginRecord.setCity(input.getCity());
		userFirstLoginRecord.setChannel(input.getChannel());
		userFirstLoginRecord.setBrand(input.getBrand());
		userFirstLoginRecord.setFirstLoginAt(input.getFirstLoginAt());
		userFirstLoginRecord.setCreatedAt(input.getCreatedAt());
		userFirstLoginRecord.setUpdatedAt(input.getUpdatedAt());
		userFirstLoginRecord.setIsolationType(input.getIsolationType());
		userFirstLoginRecord.setLoginType(input.getLoginType());
		return userFirstLoginRecord;
	}

	public UserFirstTemp convert1(UserFirstTemp input) {
		UserFirstTemp userFirstTemp = new UserFirstTemp();
		userFirstTemp.setUid(input.getUid());
		userFirstTemp.setProvince(input.getProvince());
		userFirstTemp.setCity(input.getCity());
		userFirstTemp.setFromAppName(input.getFromAppName());
		userFirstTemp.setFirstCjjId(input.getFirstCjjId());
		userFirstTemp.setStatus(input.getStatus());
		userFirstTemp.setCreatedAt(input.getCreatedAt());
		userFirstTemp.setUpdatedAt(input.getUpdatedAt());
		return userFirstTemp;
	}

	public UserLockRegister convert1(UserLockRegister input) {
		UserLockRegister userLockRegister = new UserLockRegister();
		userLockRegister.setId(input.getId());
		userLockRegister.setUid(input.getUid());
		userLockRegister.setMobile(input.getMobile());
		userLockRegister.setLockStatus(input.getLockStatus());
		userLockRegister.setUpdatedAt(input.getUpdatedAt());
		userLockRegister.setCreatedAt(input.getCreatedAt());
		return userLockRegister;
	}

	public UserLockRegisterExample convert1(UserLockRegisterExample input) {
		UserLockRegisterExample userLockRegisterExample = new UserLockRegisterExample();
		userLockRegisterExample.setOrderByClause(input.getOrderByClause());
		userLockRegisterExample.setDistinct(input.isDistinct());
		return userLockRegisterExample;
	}

	public UserLoginRecord convert1(UserLoginRecord input) {
		UserLoginRecord userLoginRecord = new UserLoginRecord();
		userLoginRecord.setId(input.getId());
		userLoginRecord.setUid(input.getUid());
		userLoginRecord.setMobile(input.getMobile());
		userLoginRecord.setCjjId(input.getCjjId());
		userLoginRecord.setAppName(input.getAppName());
		userLoginRecord.setSessionId(input.getSessionId());
		userLoginRecord.setOsName(input.getOsName());
		userLoginRecord.setImei(input.getImei());
		userLoginRecord.setIdfaUuid(input.getIdfaUuid());
		userLoginRecord.setCreatedAt(input.getCreatedAt());
		return userLoginRecord;
	}

	public UserLoginRecordFirstTemp convert1(UserLoginRecordFirstTemp input) {
		UserLoginRecordFirstTemp userLoginRecordFirstTemp = new UserLoginRecordFirstTemp();
		userLoginRecordFirstTemp.setId(input.getId());
		userLoginRecordFirstTemp.setUid(input.getUid());
		userLoginRecordFirstTemp.setCjjId(input.getCjjId());
		userLoginRecordFirstTemp.setAppName(input.getAppName());
		userLoginRecordFirstTemp.setOsName(input.getOsName());
		userLoginRecordFirstTemp.setImei(input.getImei());
		userLoginRecordFirstTemp.setCreatedAt(input.getCreatedAt());
		userLoginRecordFirstTemp.setUpdatedAt(input.getUpdatedAt());
		return userLoginRecordFirstTemp;
	}

	public UserPendingMessage convert1(UserPendingMessage input) {
		UserPendingMessage userPendingMessage = new UserPendingMessage();
		userPendingMessage.setId(input.getId());
		userPendingMessage.setUid(input.getUid());
		userPendingMessage.setAppName(input.getAppName());
		userPendingMessage.setContent(input.getContent());
		userPendingMessage.setMsgTitle(input.getMsgTitle());
		userPendingMessage.setType(input.getType());
		userPendingMessage.setJumpUrl(input.getJumpUrl());
		userPendingMessage.setViewUrl(input.getViewUrl());
		userPendingMessage.setItemMeta(input.getItemMeta());
		userPendingMessage.setCreatedAt(input.getCreatedAt());
		userPendingMessage.setCreatedBy(input.getCreatedBy());
		userPendingMessage.setUpdatedAt(input.getUpdatedAt());
		userPendingMessage.setUpdatedBy(input.getUpdatedBy());
		return userPendingMessage;
	}

	public UserTemp1 convert1(UserTemp1 input) {
		UserTemp1 userTemp1 = new UserTemp1();
		userTemp1.setUid(input.getUid());
		userTemp1.setAvatar(input.getAvatar());
		userTemp1.setStatus(input.getStatus());
		userTemp1.setCreatedAt(input.getCreatedAt());
		userTemp1.setUpdatedAt(input.getUpdatedAt());
		return userTemp1;
	}

	public UserTmp convert1(UserTmp input) {
		UserTmp userTmp = new UserTmp();
		userTmp.setUid(input.getUid());
		userTmp.setMobile(input.getMobile());
		userTmp.setNickname(input.getNickname());
		userTmp.setGender(input.getGender());
		userTmp.setCreatedAt(input.getCreatedAt());
		userTmp.setUpdatedAt(input.getUpdatedAt());
		userTmp.setFromAppName(input.getFromAppName());
		return userTmp;
	}

	public UserWechatDataDetail convert1(UserWechatDataDetail input) {
		UserWechatDataDetail userWechatDataDetail = new UserWechatDataDetail();
		userWechatDataDetail.setId(input.getId());
		userWechatDataDetail.setBatchNo(input.getBatchNo());
		userWechatDataDetail.setUid(input.getUid());
		userWechatDataDetail.setOpenid(input.getOpenid());
		userWechatDataDetail.setStatus(input.getStatus());
		userWechatDataDetail.setBindStatus(input.getBindStatus());
		userWechatDataDetail.setCreatedAt(input.getCreatedAt());
		userWechatDataDetail.setUpdatedAt(input.getUpdatedAt());
		return userWechatDataDetail;
	}

	public UserWechatDataLog convert1(UserWechatDataLog input) {
		UserWechatDataLog userWechatDataLog = new UserWechatDataLog();
		userWechatDataLog.setId(input.getId());
		userWechatDataLog.setBatchNo(input.getBatchNo());
		userWechatDataLog.setAuditStatus(input.getAuditStatus());
		userWechatDataLog.setType(input.getType());
		userWechatDataLog.setTotalNum(input.getTotalNum());
		userWechatDataLog.setSuccessNum(input.getSuccessNum());
		userWechatDataLog.setFailNum(input.getFailNum());
		userWechatDataLog.setCreatedAt(input.getCreatedAt());
		userWechatDataLog.setUpdatedAt(input.getUpdatedAt());
		userWechatDataLog.setOperator(input.getOperator());
		userWechatDataLog.setReviewer(input.getReviewer());
		userWechatDataLog.setUserData(input.getUserData());
		return userWechatDataLog;
	}

	public UserWeixinInfo convert1(UserWeixinInfo input) {
		UserWeixinInfo userWeixinInfo = new UserWeixinInfo();
		userWeixinInfo.setId(input.getId());
		userWeixinInfo.setOpenId(input.getOpenId());
		userWeixinInfo.setUnionId(input.getUnionId());
		userWeixinInfo.setUid(input.getUid());
		userWeixinInfo.setUserInfo(input.getUserInfo());
		userWeixinInfo.setCreatedAt(input.getCreatedAt());
		userWeixinInfo.setUpdatedAt(input.getUpdatedAt());
		userWeixinInfo.setBindAt(input.getBindAt());
		userWeixinInfo.setBindStatus(input.getBindStatus());
		return userWeixinInfo;
	}

	public WeixinUser convert1(WeixinUser input) {
		WeixinUser weixinUser = new WeixinUser();
		weixinUser.setId(input.getId());
		weixinUser.setOpenId(input.getOpenId());
		weixinUser.setUnionId(input.getUnionId());
		weixinUser.setBindFrom(input.getBindFrom());
		weixinUser.setUid(input.getUid());
		weixinUser.setNickname(input.getNickname());
		weixinUser.setUserInfo(input.getUserInfo());
		weixinUser.setCreatedAt(input.getCreatedAt());
		weixinUser.setUpdatedAt(input.getUpdatedAt());
		weixinUser.setStatus(input.getStatus());
		weixinUser.setFirstFollowAt(input.getFirstFollowAt());
		weixinUser.setLastUnfollowAt(input.getLastUnfollowAt());
		weixinUser.setBindAt(input.getBindAt());
		weixinUser.setBindStatus(input.getBindStatus());
		return weixinUser;
	}


	public AppBasic convert1(AppBasic input) {
		AppBasic appBasic = new AppBasic();
		appBasic.setCjjId(input.getCjjId());
		appBasic.setTdId(input.getTdId());
		return appBasic;
	}

	public AuthorizeDeviceForm convert1(AuthorizeDeviceForm input) {
		AuthorizeDeviceForm authorizeDeviceForm = new AuthorizeDeviceForm();
		authorizeDeviceForm.setMobile(input.getMobile());
		authorizeDeviceForm.setDeviceInfo(input.getDeviceInfo());
		return authorizeDeviceForm;

	}

	public BindWeixinForm convert1(BindWeixinForm input) {
		BindWeixinForm bindWeixinForm = new BindWeixinForm();
		bindWeixinForm.setC(input.getC());
		bindWeixinForm.setAppId(input.getAppId());
		bindWeixinForm.setOpenId(input.getOpenId());
		bindWeixinForm.setToken(input.getToken());
		bindWeixinForm.setUnionId(input.getUnionId());
		return bindWeixinForm;
	}

	public CipherTextForm convert1(CipherTextForm input) {
		CipherTextForm cipherTextForm = new CipherTextForm();
		cipherTextForm.setC(input.getC());
		cipherTextForm.setToken(input.getToken());
		cipherTextForm.setDeviceInfo(input.getDeviceInfo());
		cipherTextForm.setUid(input.getUid());
		cipherTextForm.setCjjId(input.getCjjId());
		cipherTextForm.setTdId(input.getTdId());
		return cipherTextForm;
	}

	public ExAccountForm convert1(ExAccountForm input) {
		ExAccountForm exAccountForm = new ExAccountForm();
		exAccountForm.setFrom(input.getFrom());
		exAccountForm.setOpenId(input.getOpenId());
		exAccountForm.setUserInfo(input.getUserInfo());
		exAccountForm.setDeviceInfo(input.getDeviceInfo());
		exAccountForm.setUid(input.getUid());
		exAccountForm.setCjjId(input.getCjjId());
		exAccountForm.setTdId(input.getTdId());
		return exAccountForm;

	}

	public OpenLoginForm convert1(OpenLoginForm input) {
		OpenLoginForm openLoginForm = new OpenLoginForm();
		openLoginForm.setMobile(input.getMobile());
		return openLoginForm;
	}

	public PendingMessageForm convert1(PendingMessageForm input) {
		PendingMessageForm pendingMessageForm = new PendingMessageForm();
		pendingMessageForm.setAppName(input.getAppName());
		pendingMessageForm.setUid(input.getUid());
		pendingMessageForm.setContent(input.getContent());
		pendingMessageForm.setMsgTitle(input.getMsgTitle());
		pendingMessageForm.setType(input.getType());
		pendingMessageForm.setJumpUrl(input.getJumpUrl());
		pendingMessageForm.setViewUrl(input.getViewUrl());
		pendingMessageForm.setItemMeta(input.getItemMeta());
		return pendingMessageForm;

	}

	public PushMessageForm convert1(PushMessageForm input) {
		PushMessageForm pushMessageForm = new PushMessageForm();
		pushMessageForm.setAppName(input.getAppName());
		pushMessageForm.setMsgTitle(input.getMsgTitle());
		pushMessageForm.setContent(input.getContent());
		pushMessageForm.setItemMeta(input.getItemMeta());
		pushMessageForm.setType(input.getType());
		pushMessageForm.setMobile(input.getMobile());
		pushMessageForm.setUid(input.getUid());
		pushMessageForm.setViewUrl(input.getViewUrl());
		pushMessageForm.setJumpUrl(input.getJumpUrl());
		pushMessageForm.setUids(input.getUids());
		pushMessageForm.setMobiles(input.getMobiles());
		return pushMessageForm;

	}

	public SaveAppForm convert1(SaveAppForm input) {
		SaveAppForm saveAppForm = new SaveAppForm();
		saveAppForm.setAndroidId(input.getAndroidId());
		saveAppForm.setInnerAppVersion(input.getInnerAppVersion());
		saveAppForm.setOsName(input.getOsName());
		saveAppForm.setPushProvider(input.getPushProvider());
		saveAppForm.setDeviceToken(input.getDeviceToken());
		saveAppForm.setIdfaUUID(input.getIdfaUUID());
		saveAppForm.setImei(input.getImei());
		saveAppForm.setBuiltInChannel(input.getBuiltInChannel());
		saveAppForm.setOaid(input.getOaid());
		saveAppForm.setCjjId(input.getCjjId());
		saveAppForm.setTdId(input.getTdId());
		return saveAppForm;

	}

	public TransPasswordForm convert1(TransPasswordForm input) {
		TransPasswordForm transPasswordForm = new TransPasswordForm();
		transPasswordForm.setSkVersion(input.getSkVersion());
		transPasswordForm.setUid(input.getUid());
		transPasswordForm.setCipherTransPwd(input.getCipherTransPwd());
		return transPasswordForm;
	}

	public TrustedLoginForm convert1(TrustedLoginForm input) {
		TrustedLoginForm trustedLoginForm = new TrustedLoginForm();
		trustedLoginForm.setMobile(input.getMobile());
		trustedLoginForm.setTrustToken(input.getTrustToken());
		trustedLoginForm.setDeviceInfo(input.getDeviceInfo());
		return trustedLoginForm;
	}

	public UidForm convert1(UidForm input) {
		UidForm uidForm = new UidForm();
		uidForm.setUid(input.getUid());
		uidForm.setCjjId(input.getCjjId());
		uidForm.setTdId(input.getTdId());
		return uidForm;

	}

	public UnbindExAccountForm convert1(UnbindExAccountForm input) {
		UnbindExAccountForm unbindExAccountForm = new UnbindExAccountForm();
		unbindExAccountForm.setUserToken(input.getUserToken());
		unbindExAccountForm.setFrom(input.getFrom());
		unbindExAccountForm.setOpenId(input.getOpenId());
		unbindExAccountForm.setUserInfo(input.getUserInfo());
		unbindExAccountForm.setDeviceInfo(input.getDeviceInfo());
		unbindExAccountForm.setUid(input.getUid());
		unbindExAccountForm.setCjjId(input.getCjjId());
		unbindExAccountForm.setTdId(input.getTdId());
		return unbindExAccountForm;

	}

	public UserProfileForm convert1(UserProfileForm input) {
		UserProfileForm userProfileForm = new UserProfileForm();
		userProfileForm.setBiometricType(input.getBiometricType());
		userProfileForm.setNickname(input.getNickname());
		userProfileForm.setSignature(input.getSignature());
		userProfileForm.setAvatar(input.getAvatar());
		userProfileForm.setBrPaySetFlag(input.getBrPaySetFlag());
		userProfileForm.setEmail(input.getEmail());
		userProfileForm.setUid(input.getUid());
		userProfileForm.setCjjId(input.getCjjId());
		userProfileForm.setTdId(input.getTdId());
		return userProfileForm;

	}

	public WeixinLoginAndBindForm convert1(WeixinLoginAndBindForm input) {
		WeixinLoginAndBindForm weixinLoginAndBindForm = new WeixinLoginAndBindForm();
		weixinLoginAndBindForm.setMobile(input.getMobile());
		weixinLoginAndBindForm.setCipherLoginPwd(input.getCipherLoginPwd());
		weixinLoginAndBindForm.setSkVersion(input.getSkVersion());
		weixinLoginAndBindForm.setAppId(input.getAppId());
		weixinLoginAndBindForm.setOpenId(input.getOpenId());
		weixinLoginAndBindForm.setUnionId(input.getUnionId());
		return weixinLoginAndBindForm;

	}

	public WeixinRegisterAndBindForm convert1(WeixinRegisterAndBindForm input) {
		WeixinRegisterAndBindForm weixinRegisterAndBindForm = new WeixinRegisterAndBindForm();
		weixinRegisterAndBindForm.setMobile(input.getMobile());
		weixinRegisterAndBindForm.setCipherLoginPwd(input.getCipherLoginPwd());
		weixinRegisterAndBindForm.setSkVersion(input.getSkVersion());
		weixinRegisterAndBindForm.setVcode(input.getVcode());
		weixinRegisterAndBindForm.setSeqNo(input.getSeqNo());
		weixinRegisterAndBindForm.setAppId(input.getAppId());
		weixinRegisterAndBindForm.setOpenId(input.getOpenId());
		weixinRegisterAndBindForm.setUnionId(input.getUnionId());
		return weixinRegisterAndBindForm;
	}
	public App convert2(App input) {
		App app = new App();
		app.setCjjId(input.getCjjId());
		app.setInnerAppVersion(input.getInnerAppVersion());
		app.setOsName(input.getOsName());
		app.setAppName(input.getAppName());
		app.setTdId(input.getTdId());
		app.setDeviceToken(input.getDeviceToken());
		app.setPushProvider(input.getPushProvider());
		app.setCreatedAt(input.getCreatedAt());
		app.setUpdatedAt(input.getUpdatedAt());
		app.setIdfaUUID(input.getIdfaUUID());
		app.setImei(input.getImei());
		app.setOaid(input.getOaid());
		return app;
	}

	public AppAction convert2(AppAction input) {
		AppAction appAction = new AppAction();
		appAction.setCjjId(input.getCjjId());
		appAction.setAction(input.getAction());
		appAction.setData(input.getData());
		appAction.setRetriesToday(input.getRetriesToday());
		appAction.setLastActAt(input.getLastActAt());
		return appAction;
	}

	public AppChannel convert2(AppChannel input) {
		AppChannel appChannel = new AppChannel();
		appChannel.setId(input.getId());
		appChannel.setTdid(input.getTdid());
		appChannel.setAppName(input.getAppName());
		appChannel.setSpreadUrl(input.getSpreadUrl());
		appChannel.setSpreadName(input.getSpreadName());
		appChannel.setChannelPackageId(input.getChannelPackageId());
		appChannel.setActivatedAt(input.getActivatedAt());
		appChannel.setClickTime(input.getClickTime());
		appChannel.setCreatedAt(input.getCreatedAt());
		return appChannel;
	}

	public LongSession convert2(LongSession input) {
		LongSession longSession = new LongSession();
		longSession.setId(input.getId());
		longSession.setUid(input.getUid());
		longSession.setAppName(input.getAppName());
		longSession.setSessionId(input.getSessionId());
		longSession.setPreSessionId(input.getPreSessionId());
		longSession.setDeviceId(input.getDeviceId());
		longSession.setCreatedAt(input.getCreatedAt());
		longSession.setUpdatedAt(input.getUpdatedAt());
		return longSession;
	}

	public PushMessage convert2(PushMessage input) {
		PushMessage pushMessage = new PushMessage();
		pushMessage.setAppName(input.getAppName());
		pushMessage.setMsgTitle(input.getMsgTitle());
		pushMessage.setContent(input.getContent());
		pushMessage.setItemMeta(input.getItemMeta());
		pushMessage.setType(input.getType());
		pushMessage.setUid(input.getUid());
		pushMessage.setViewUrl(input.getViewUrl());
		pushMessage.setJumpUrl(input.getJumpUrl());
		pushMessage.setUids(input.getUids());
		pushMessage.setMobiles(input.getMobiles());
		return pushMessage;
	}

	public Session convert2(Session input) {
		Session session = new Session();
		session.setSessionId(input.getSessionId());
		session.setUid(input.getUid());
		session.setAppName(input.getAppName());
		session.setDeviceId(input.getDeviceId());
		session.setCreatedAt(input.getCreatedAt());
		session.setUpdatedAt(input.getUpdatedAt());
		return session;
	}

	public User convert2(User input) {
		User user = new User();
		user.setStatus(input.getStatus());
		user.setNickname(input.getNickname());
		user.setGender(input.getGender());
		user.setProvince(input.getProvince());
		user.setCity(input.getCity());
		user.setAvatar(input.getAvatar());
		user.setSignature(input.getSignature());
		user.setUid(input.getUid());
		user.setMobile(input.getMobile());
		user.setCreatedAt(input.getCreatedAt());
		user.setUpdatedAt(input.getUpdatedAt());
		user.setFromAppName(input.getFromAppName());
		user.setReferer(input.getReferer());
		user.setFirstCjjId(input.getFirstCjjId());
		user.setBrPaySetFlag(input.getBrPaySetFlag());
		user.setEmail(input.getEmail());
		return user;
	}

	public UserAuthorizedDevice convert2(UserAuthorizedDevice input) {
		UserAuthorizedDevice userAuthorizedDevice = new UserAuthorizedDevice();
		userAuthorizedDevice.setId(input.getId());
		userAuthorizedDevice.setCjjId(input.getCjjId());
		userAuthorizedDevice.setOsName(input.getOsName());
		userAuthorizedDevice.setImei(input.getImei());
		userAuthorizedDevice.setIdfaUuid(input.getIdfaUuid());
		userAuthorizedDevice.setUid(input.getUid());
		userAuthorizedDevice.setDeviceModel(input.getDeviceModel());
		userAuthorizedDevice.setDeviceName(input.getDeviceName());
		return userAuthorizedDevice;
	}

	public UserChannel convert2(UserChannel input) {
		UserChannel userChannel = new UserChannel();
		userChannel.setUid(input.getUid());
		userChannel.setMobile(input.getMobile());
		userChannel.setFromAppName(input.getFromAppName());
		userChannel.setChannel(input.getChannel());
		userChannel.setCreatedAt(input.getCreatedAt());
		return userChannel;
	}

	public UserClosedListHistory convert2(UserClosedListHistory input) {
		UserClosedListHistory userClosedListHistory = new UserClosedListHistory();
		userClosedListHistory.setUid(input.getUid());
		userClosedListHistory.setMobile(input.getMobile());
		userClosedListHistory.setStatus(input.getStatus());
		userClosedListHistory.setCreatedAt(input.getCreatedAt());
		userClosedListHistory.setUpdatedAt(input.getUpdatedAt());
		return userClosedListHistory;
	}

	public UserEventLog convert2(UserEventLog input) {
		UserEventLog userEventLog = new UserEventLog();
		userEventLog.setId(input.getId());
		userEventLog.setUid(input.getUid());
		userEventLog.setMobile(input.getMobile());
		userEventLog.setEvent(input.getEvent());
		userEventLog.setEventInfo(input.getEventInfo());
		userEventLog.setEventAt(input.getEventAt());
		userEventLog.setCreatedAt(input.getCreatedAt());
		userEventLog.setUpdatedAt(input.getUpdatedAt());
		return userEventLog;
	}

	public UserFirstLoginRecord convert2(UserFirstLoginRecord input) {
		UserFirstLoginRecord userFirstLoginRecord = new UserFirstLoginRecord();
		userFirstLoginRecord.setId(input.getId());
		userFirstLoginRecord.setUid(input.getUid());
		userFirstLoginRecord.setFirstCjjId(input.getFirstCjjId());
		userFirstLoginRecord.setAppName(input.getAppName());
		userFirstLoginRecord.setInnerAppVersion(input.getInnerAppVersion());
		userFirstLoginRecord.setOsName(input.getOsName());
		userFirstLoginRecord.setProvince(input.getProvince());
		userFirstLoginRecord.setCity(input.getCity());
		userFirstLoginRecord.setChannel(input.getChannel());
		userFirstLoginRecord.setBrand(input.getBrand());
		userFirstLoginRecord.setFirstLoginAt(input.getFirstLoginAt());
		userFirstLoginRecord.setCreatedAt(input.getCreatedAt());
		userFirstLoginRecord.setUpdatedAt(input.getUpdatedAt());
		userFirstLoginRecord.setIsolationType(input.getIsolationType());
		userFirstLoginRecord.setLoginType(input.getLoginType());
		return userFirstLoginRecord;
	}

	public UserFirstTemp convert2(UserFirstTemp input) {
		UserFirstTemp userFirstTemp = new UserFirstTemp();
		userFirstTemp.setUid(input.getUid());
		userFirstTemp.setProvince(input.getProvince());
		userFirstTemp.setCity(input.getCity());
		userFirstTemp.setFromAppName(input.getFromAppName());
		userFirstTemp.setFirstCjjId(input.getFirstCjjId());
		userFirstTemp.setStatus(input.getStatus());
		userFirstTemp.setCreatedAt(input.getCreatedAt());
		userFirstTemp.setUpdatedAt(input.getUpdatedAt());
		return userFirstTemp;
	}

	public UserLockRegister convert2(UserLockRegister input) {
		UserLockRegister userLockRegister = new UserLockRegister();
		userLockRegister.setId(input.getId());
		userLockRegister.setUid(input.getUid());
		userLockRegister.setMobile(input.getMobile());
		userLockRegister.setLockStatus(input.getLockStatus());
		userLockRegister.setUpdatedAt(input.getUpdatedAt());
		userLockRegister.setCreatedAt(input.getCreatedAt());
		return userLockRegister;
	}

	public UserLockRegisterExample convert2(UserLockRegisterExample input) {
		UserLockRegisterExample userLockRegisterExample = new UserLockRegisterExample();
		userLockRegisterExample.setOrderByClause(input.getOrderByClause());
		userLockRegisterExample.setDistinct(input.isDistinct());
		return userLockRegisterExample;
	}

	public UserLoginRecord convert2(UserLoginRecord input) {
		UserLoginRecord userLoginRecord = new UserLoginRecord();
		userLoginRecord.setId(input.getId());
		userLoginRecord.setUid(input.getUid());
		userLoginRecord.setMobile(input.getMobile());
		userLoginRecord.setCjjId(input.getCjjId());
		userLoginRecord.setAppName(input.getAppName());
		userLoginRecord.setSessionId(input.getSessionId());
		userLoginRecord.setOsName(input.getOsName());
		userLoginRecord.setImei(input.getImei());
		userLoginRecord.setIdfaUuid(input.getIdfaUuid());
		userLoginRecord.setCreatedAt(input.getCreatedAt());
		return userLoginRecord;
	}

	public UserLoginRecordFirstTemp convert2(UserLoginRecordFirstTemp input) {
		UserLoginRecordFirstTemp userLoginRecordFirstTemp = new UserLoginRecordFirstTemp();
		userLoginRecordFirstTemp.setId(input.getId());
		userLoginRecordFirstTemp.setUid(input.getUid());
		userLoginRecordFirstTemp.setCjjId(input.getCjjId());
		userLoginRecordFirstTemp.setAppName(input.getAppName());
		userLoginRecordFirstTemp.setOsName(input.getOsName());
		userLoginRecordFirstTemp.setImei(input.getImei());
		userLoginRecordFirstTemp.setCreatedAt(input.getCreatedAt());
		userLoginRecordFirstTemp.setUpdatedAt(input.getUpdatedAt());
		return userLoginRecordFirstTemp;
	}

	public UserPendingMessage convert2(UserPendingMessage input) {
		UserPendingMessage userPendingMessage = new UserPendingMessage();
		userPendingMessage.setId(input.getId());
		userPendingMessage.setUid(input.getUid());
		userPendingMessage.setAppName(input.getAppName());
		userPendingMessage.setContent(input.getContent());
		userPendingMessage.setMsgTitle(input.getMsgTitle());
		userPendingMessage.setType(input.getType());
		userPendingMessage.setJumpUrl(input.getJumpUrl());
		userPendingMessage.setViewUrl(input.getViewUrl());
		userPendingMessage.setItemMeta(input.getItemMeta());
		userPendingMessage.setCreatedAt(input.getCreatedAt());
		userPendingMessage.setCreatedBy(input.getCreatedBy());
		userPendingMessage.setUpdatedAt(input.getUpdatedAt());
		userPendingMessage.setUpdatedBy(input.getUpdatedBy());
		return userPendingMessage;
	}

	public UserTemp1 convert2(UserTemp1 input) {
		UserTemp1 userTemp1 = new UserTemp1();
		userTemp1.setUid(input.getUid());
		userTemp1.setAvatar(input.getAvatar());
		userTemp1.setStatus(input.getStatus());
		userTemp1.setCreatedAt(input.getCreatedAt());
		userTemp1.setUpdatedAt(input.getUpdatedAt());
		return userTemp1;
	}

	public UserTmp convert2(UserTmp input) {
		UserTmp userTmp = new UserTmp();
		userTmp.setUid(input.getUid());
		userTmp.setMobile(input.getMobile());
		userTmp.setNickname(input.getNickname());
		userTmp.setGender(input.getGender());
		userTmp.setCreatedAt(input.getCreatedAt());
		userTmp.setUpdatedAt(input.getUpdatedAt());
		userTmp.setFromAppName(input.getFromAppName());
		return userTmp;
	}

	public UserWechatDataDetail convert2(UserWechatDataDetail input) {
		UserWechatDataDetail userWechatDataDetail = new UserWechatDataDetail();
		userWechatDataDetail.setId(input.getId());
		userWechatDataDetail.setBatchNo(input.getBatchNo());
		userWechatDataDetail.setUid(input.getUid());
		userWechatDataDetail.setOpenid(input.getOpenid());
		userWechatDataDetail.setStatus(input.getStatus());
		userWechatDataDetail.setBindStatus(input.getBindStatus());
		userWechatDataDetail.setCreatedAt(input.getCreatedAt());
		userWechatDataDetail.setUpdatedAt(input.getUpdatedAt());
		return userWechatDataDetail;
	}

	public UserWechatDataLog convert2(UserWechatDataLog input) {
		UserWechatDataLog userWechatDataLog = new UserWechatDataLog();
		userWechatDataLog.setId(input.getId());
		userWechatDataLog.setBatchNo(input.getBatchNo());
		userWechatDataLog.setAuditStatus(input.getAuditStatus());
		userWechatDataLog.setType(input.getType());
		userWechatDataLog.setTotalNum(input.getTotalNum());
		userWechatDataLog.setSuccessNum(input.getSuccessNum());
		userWechatDataLog.setFailNum(input.getFailNum());
		userWechatDataLog.setCreatedAt(input.getCreatedAt());
		userWechatDataLog.setUpdatedAt(input.getUpdatedAt());
		userWechatDataLog.setOperator(input.getOperator());
		userWechatDataLog.setReviewer(input.getReviewer());
		userWechatDataLog.setUserData(input.getUserData());
		return userWechatDataLog;
	}

	public UserWeixinInfo convert2(UserWeixinInfo input) {
		UserWeixinInfo userWeixinInfo = new UserWeixinInfo();
		userWeixinInfo.setId(input.getId());
		userWeixinInfo.setOpenId(input.getOpenId());
		userWeixinInfo.setUnionId(input.getUnionId());
		userWeixinInfo.setUid(input.getUid());
		userWeixinInfo.setUserInfo(input.getUserInfo());
		userWeixinInfo.setCreatedAt(input.getCreatedAt());
		userWeixinInfo.setUpdatedAt(input.getUpdatedAt());
		userWeixinInfo.setBindAt(input.getBindAt());
		userWeixinInfo.setBindStatus(input.getBindStatus());
		return userWeixinInfo;
	}

	public WeixinUser convert2(WeixinUser input) {
		WeixinUser weixinUser = new WeixinUser();
		weixinUser.setId(input.getId());
		weixinUser.setOpenId(input.getOpenId());
		weixinUser.setUnionId(input.getUnionId());
		weixinUser.setBindFrom(input.getBindFrom());
		weixinUser.setUid(input.getUid());
		weixinUser.setNickname(input.getNickname());
		weixinUser.setUserInfo(input.getUserInfo());
		weixinUser.setCreatedAt(input.getCreatedAt());
		weixinUser.setUpdatedAt(input.getUpdatedAt());
		weixinUser.setStatus(input.getStatus());
		weixinUser.setFirstFollowAt(input.getFirstFollowAt());
		weixinUser.setLastUnfollowAt(input.getLastUnfollowAt());
		weixinUser.setBindAt(input.getBindAt());
		weixinUser.setBindStatus(input.getBindStatus());
		return weixinUser;
	}


	public AppBasic convert2(AppBasic input) {
		AppBasic appBasic = new AppBasic();
		appBasic.setCjjId(input.getCjjId());
		appBasic.setTdId(input.getTdId());
		return appBasic;
	}

	public AuthorizeDeviceForm convert2(AuthorizeDeviceForm input) {
		AuthorizeDeviceForm authorizeDeviceForm = new AuthorizeDeviceForm();
		authorizeDeviceForm.setMobile(input.getMobile());
		authorizeDeviceForm.setDeviceInfo(input.getDeviceInfo());
		return authorizeDeviceForm;

	}

	public BindWeixinForm convert2(BindWeixinForm input) {
		BindWeixinForm bindWeixinForm = new BindWeixinForm();
		bindWeixinForm.setC(input.getC());
		bindWeixinForm.setAppId(input.getAppId());
		bindWeixinForm.setOpenId(input.getOpenId());
		bindWeixinForm.setToken(input.getToken());
		bindWeixinForm.setUnionId(input.getUnionId());
		return bindWeixinForm;
	}

	public CipherTextForm convert2(CipherTextForm input) {
		CipherTextForm cipherTextForm = new CipherTextForm();
		cipherTextForm.setC(input.getC());
		cipherTextForm.setToken(input.getToken());
		cipherTextForm.setDeviceInfo(input.getDeviceInfo());
		cipherTextForm.setUid(input.getUid());
		cipherTextForm.setCjjId(input.getCjjId());
		cipherTextForm.setTdId(input.getTdId());
		return cipherTextForm;
	}

	public ExAccountForm convert2(ExAccountForm input) {
		ExAccountForm exAccountForm = new ExAccountForm();
		exAccountForm.setFrom(input.getFrom());
		exAccountForm.setOpenId(input.getOpenId());
		exAccountForm.setUserInfo(input.getUserInfo());
		exAccountForm.setDeviceInfo(input.getDeviceInfo());
		exAccountForm.setUid(input.getUid());
		exAccountForm.setCjjId(input.getCjjId());
		exAccountForm.setTdId(input.getTdId());
		return exAccountForm;

	}

	public OpenLoginForm convert2(OpenLoginForm input) {
		OpenLoginForm openLoginForm = new OpenLoginForm();
		openLoginForm.setMobile(input.getMobile());
		return openLoginForm;
	}

	public PendingMessageForm convert2(PendingMessageForm input) {
		PendingMessageForm pendingMessageForm = new PendingMessageForm();
		pendingMessageForm.setAppName(input.getAppName());
		pendingMessageForm.setUid(input.getUid());
		pendingMessageForm.setContent(input.getContent());
		pendingMessageForm.setMsgTitle(input.getMsgTitle());
		pendingMessageForm.setType(input.getType());
		pendingMessageForm.setJumpUrl(input.getJumpUrl());
		pendingMessageForm.setViewUrl(input.getViewUrl());
		pendingMessageForm.setItemMeta(input.getItemMeta());
		return pendingMessageForm;

	}

	public PushMessageForm convert2(PushMessageForm input) {
		PushMessageForm pushMessageForm = new PushMessageForm();
		pushMessageForm.setAppName(input.getAppName());
		pushMessageForm.setMsgTitle(input.getMsgTitle());
		pushMessageForm.setContent(input.getContent());
		pushMessageForm.setItemMeta(input.getItemMeta());
		pushMessageForm.setType(input.getType());
		pushMessageForm.setMobile(input.getMobile());
		pushMessageForm.setUid(input.getUid());
		pushMessageForm.setViewUrl(input.getViewUrl());
		pushMessageForm.setJumpUrl(input.getJumpUrl());
		pushMessageForm.setUids(input.getUids());
		pushMessageForm.setMobiles(input.getMobiles());
		return pushMessageForm;

	}

	public SaveAppForm convert2(SaveAppForm input) {
		SaveAppForm saveAppForm = new SaveAppForm();
		saveAppForm.setAndroidId(input.getAndroidId());
		saveAppForm.setInnerAppVersion(input.getInnerAppVersion());
		saveAppForm.setOsName(input.getOsName());
		saveAppForm.setPushProvider(input.getPushProvider());
		saveAppForm.setDeviceToken(input.getDeviceToken());
		saveAppForm.setIdfaUUID(input.getIdfaUUID());
		saveAppForm.setImei(input.getImei());
		saveAppForm.setBuiltInChannel(input.getBuiltInChannel());
		saveAppForm.setOaid(input.getOaid());
		saveAppForm.setCjjId(input.getCjjId());
		saveAppForm.setTdId(input.getTdId());
		return saveAppForm;

	}

	public TransPasswordForm convert2(TransPasswordForm input) {
		TransPasswordForm transPasswordForm = new TransPasswordForm();
		transPasswordForm.setSkVersion(input.getSkVersion());
		transPasswordForm.setUid(input.getUid());
		transPasswordForm.setCipherTransPwd(input.getCipherTransPwd());
		return transPasswordForm;
	}

	public TrustedLoginForm convert2(TrustedLoginForm input) {
		TrustedLoginForm trustedLoginForm = new TrustedLoginForm();
		trustedLoginForm.setMobile(input.getMobile());
		trustedLoginForm.setTrustToken(input.getTrustToken());
		trustedLoginForm.setDeviceInfo(input.getDeviceInfo());
		return trustedLoginForm;
	}

	public UidForm convert2(UidForm input) {
		UidForm uidForm = new UidForm();
		uidForm.setUid(input.getUid());
		uidForm.setCjjId(input.getCjjId());
		uidForm.setTdId(input.getTdId());
		return uidForm;

	}

	public UnbindExAccountForm convert2(UnbindExAccountForm input) {
		UnbindExAccountForm unbindExAccountForm = new UnbindExAccountForm();
		unbindExAccountForm.setUserToken(input.getUserToken());
		unbindExAccountForm.setFrom(input.getFrom());
		unbindExAccountForm.setOpenId(input.getOpenId());
		unbindExAccountForm.setUserInfo(input.getUserInfo());
		unbindExAccountForm.setDeviceInfo(input.getDeviceInfo());
		unbindExAccountForm.setUid(input.getUid());
		unbindExAccountForm.setCjjId(input.getCjjId());
		unbindExAccountForm.setTdId(input.getTdId());
		return unbindExAccountForm;

	}

	public UserProfileForm convert2(UserProfileForm input) {
		UserProfileForm userProfileForm = new UserProfileForm();
		userProfileForm.setBiometricType(input.getBiometricType());
		userProfileForm.setNickname(input.getNickname());
		userProfileForm.setSignature(input.getSignature());
		userProfileForm.setAvatar(input.getAvatar());
		userProfileForm.setBrPaySetFlag(input.getBrPaySetFlag());
		userProfileForm.setEmail(input.getEmail());
		userProfileForm.setUid(input.getUid());
		userProfileForm.setCjjId(input.getCjjId());
		userProfileForm.setTdId(input.getTdId());
		return userProfileForm;

	}

	public WeixinLoginAndBindForm convert2(WeixinLoginAndBindForm input) {
		WeixinLoginAndBindForm weixinLoginAndBindForm = new WeixinLoginAndBindForm();
		weixinLoginAndBindForm.setMobile(input.getMobile());
		weixinLoginAndBindForm.setCipherLoginPwd(input.getCipherLoginPwd());
		weixinLoginAndBindForm.setSkVersion(input.getSkVersion());
		weixinLoginAndBindForm.setAppId(input.getAppId());
		weixinLoginAndBindForm.setOpenId(input.getOpenId());
		weixinLoginAndBindForm.setUnionId(input.getUnionId());
		return weixinLoginAndBindForm;

	}

	public WeixinRegisterAndBindForm convert2(WeixinRegisterAndBindForm input) {
		WeixinRegisterAndBindForm weixinRegisterAndBindForm = new WeixinRegisterAndBindForm();
		weixinRegisterAndBindForm.setMobile(input.getMobile());
		weixinRegisterAndBindForm.setCipherLoginPwd(input.getCipherLoginPwd());
		weixinRegisterAndBindForm.setSkVersion(input.getSkVersion());
		weixinRegisterAndBindForm.setVcode(input.getVcode());
		weixinRegisterAndBindForm.setSeqNo(input.getSeqNo());
		weixinRegisterAndBindForm.setAppId(input.getAppId());
		weixinRegisterAndBindForm.setOpenId(input.getOpenId());
		weixinRegisterAndBindForm.setUnionId(input.getUnionId());
		return weixinRegisterAndBindForm;
	}

}
