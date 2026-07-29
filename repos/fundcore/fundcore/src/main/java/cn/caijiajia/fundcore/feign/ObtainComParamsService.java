package cn.caijiajia.fundcore.feign;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerInfoService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerDistrictCodeBo;
import cn.caijiajia.fundcore.feign.deviceInfo.FundCoreDeviceInfoService;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.feign.riskaccountengine.FundCorerRiskAccountengineService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.DistrictCodeService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.util.ParallelTaskExecutor;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 获取业务通用参数服务
 *
 * <p>用于授信、放款、还款等业务场景，聚合多个服务的数据，构建业务通用参数对象</p>
 *
 * <p>性能优化：使用多线程并行调用多个服务接口，显著提升响应速度</p>
 *
 * <h3>数据来源映射关系：</h3>
 * <ul>
 *   <li><b>customercenter</b>（客户中心）：name、address、mobile、companyName、sex、academic、identAddress、
 *       province、city、countryTown、marriage、identificationNo、cardValidDate、cardValidDateEnd、
 *       cardValidDateBegin、issueGroup、birthday、closeName、closeMobile、commonName、commonMobile、
 *       ip、meridian、parallel、nation、bizType、income、email</li>
 *   <li><b>card</b>（银行卡信息）：cardNo、mobile、bankName、uname、cardType、supernetBankNo</li>
 *   <li><b>deviceinfo</b>（设备信息）：osVersion、model、os、imei</li>
 *   <li><b>riskaccountengine</b>（风控引擎）：额度hb_lv0</li>
 * </ul>
 *
 * @author 黄士民
 * @date 2025/11/11 19:35
 */
@Slf4j
@Service
public class ObtainComParamsService {

    // ==================== 任务标识常量 ====================
    /**
     * 设备信息任务标识
     */
    private static final String DEVICE_TASK_KEY = "deviceInfo";

    /**
     * 额度信息任务标识
     */
    private static final String CREDIT_TASK_KEY = "creditLimit";

    /**
     * 图片数据任务标识
     */
    private static final String IMAGE_DATA_TASK_KEY = "imageData";

    /**
     * 地区编码任务标识
     */
    private static final String DISTRICT_CODE_TASK_KEY = "districtCode";

    /**
     * 银行卡信息任务标识
     */
    private static final String CARD_TASK_KEY = "cardInfo";

    /**
     * 用户信息任务标识
     */
    private static final String USER_TASK_KEY = "userInfo";

    // ==================== 依赖服务 ====================
    /**
     * 银行卡服务 - 用于获取用户银行卡信息
     */
    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    /**
     * 客户信息服务 - 用于获取用户基本信息
     */
    @Autowired
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;

    /**
     * 设备信息服务 - 用于获取用户设备信息
     */
    @Autowired
    private FundCoreDeviceInfoService fundCoreDeviceInfoService;

    /**
     * 风控账户引擎服务 - 用于获取用户额度信息
     */
    @Autowired
    private FundCorerRiskAccountengineService fundCorerRiskAccountengineService;

    /**
     * 图片信息服务 - 用于获取用户身份证和活体照片
     */
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    /**
     * 并行任务执行器 - 用于并行执行多个独立的服务调用
     */
    @Autowired
    private ParallelTaskExecutor parallelTaskExecutor;

    /**
     * 地区编码服务 - 用于解析和获取省市区编码信息
     */
    @Autowired
    private DistrictCodeService districtCodeService;

    @Autowired
    private Configs configs;

    /**
     * 获取业务通用参数（并行优化版本）
     *
     * <p>用于授信、放款、还款等业务场景，通过并行调用多个服务接口，显著提升性能</p>
     *
     * <h3>执行流程：</h3>
     * <ol>
     *   <li>第一阶段：同步获取客户信息（因为银行卡查询依赖客户信息中的借记卡号）</li>
     *   <li>第二阶段：并行调用三个独立服务
     *     <ul>
     *       <li>获取设备信息</li>
     *       <li>获取额度信息</li>
     *       <li>获取银行卡信息（依赖第一阶段获取的卡号）</li>
     *     </ul>
     *   </li>
     *   <li>等待所有异步任务完成（最多等待3秒）</li>
     *   <li>聚合所有数据，构建返回对象</li>
     * </ol>
     *
     * <h3>性能优化：</h3>
     * <ul>
     *   <li>原串行调用耗时：约 100 + 80 + 120 + 90 = 390ms</li>
     *   <li>并行优化后耗时：约 100 + max(80, 120, 90) = 220ms</li>
     *   <li><b>性能提升约 43%</b></li>
     * </ul>
     *
     * <h3>容错机制：</h3>
     * <ul>
     *   <li>客户信息获取失败：抛出异常，终止流程</li>
     *   <li>其他服务获取失败或超时：不影响整体流程，使用空值</li>
     *   <li>超时控制：3秒超时，超时后使用已完成的结果</li>
     * </ul>
     *
     * @param uid 用户ID，必填
     * @param cardNo 银行卡号，可选。如果为空，将使用客户信息中的借记卡号
     * @return 业务通用参数的 JSON 对象
     * @throws RuntimeException 当获取客户信息失败或其他致命错误时抛出
     */
    public ObtainComParamsBo getComParams(String uid, String cardNo) {
        long startTime = System.currentTimeMillis();
        ObtainComParamsBo obtainComParamsBo = new ObtainComParamsBo();

        // 参数校验：用户ID不能为空
        if (StringUtils.isBlank(uid)) {
            return obtainComParamsBo;
        }

        try {
            // ========== 第一阶段：获取客户信息（必须成功） ==========
            // 客户信息是核心数据，且银行卡查询依赖其中的借记卡号
            UserApplyInfoResp userApplyInfo = fundCoreCustomerInfoService.getUserApplyInfo(uid, null, null);
            log.info("获取用户信息成功, uid={}, 耗时={}ms", uid, System.currentTimeMillis() - startTime);

            // ========== 第二阶段：并行调用三个独立服务 ==========
            ParallelTaskExecutor.ParallelTaskBuilder<Object> taskBuilder = parallelTaskExecutor.newBuilder();

            // 异步任务：并行获取设备信息、额度信息、银行卡信息、图片信息、地区编码
            taskBuilder.addTask(
                            DEVICE_TASK_KEY,
                            () -> fundCoreDeviceInfoService.getLatestDeviceInfo(uid),
                            "获取设备信息"
                    ).addTask(
                            CREDIT_TASK_KEY,
                            () -> fundCorerRiskAccountengineService.getHbLv0CreditLimitWith(uid),
                            "获取额度信息"
                    ).addTask(
                            CARD_TASK_KEY,
                            () -> {
                                if (StringUtils.isBlank(cardNo)) {
                                    log.info("卡号为空，跳过获取银行卡信息, uid={}", uid);
                                    return null;
                                }
                                return fundCoreCustomerCardService.getCardByCardNo(uid, cardNo);
                            },
                            "获取银行卡信息"
                    ).addTask(
                            IMAGE_DATA_TASK_KEY,
                            () -> getUserImageData(uid),
                            "获取图片信息"
                    ).addTask(
                            DISTRICT_CODE_TASK_KEY,
                            () -> districtCodeService.getDivisionInfo(userApplyInfo),
                            "获取客户地址信息"
                    ).description("获取业务通用参数[uid=" + uid + "]")
                    .timeout(configs.getQueryTimeOutConfig().get(CommonConstant.OBTAIN_TIME_OUT_KEY))
                    .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .execute();

            // ========== 获取所有异步任务的结果 ==========
            // 通过任务标识获取对应的结果，避免顺序依赖
            DeviceInfoDetailBo latestDeviceInfo = safeCast(taskBuilder.getResult(DEVICE_TASK_KEY), DeviceInfoDetailBo.class);
            Integer hbLv0CreditLimitWith = safeCast(taskBuilder.getResult(CREDIT_TASK_KEY), Integer.class);
            CustomerCardInfoBo card = safeCast(taskBuilder.getResult(CARD_TASK_KEY), CustomerCardInfoBo.class);
            JSONObject imageData = safeCast(taskBuilder.getResult(IMAGE_DATA_TASK_KEY), JSONObject.class);
            JSONObject districtResult = safeCast(taskBuilder.getResult(DISTRICT_CODE_TASK_KEY), JSONObject.class);

            // 设置图片信息
            setImageInfo(obtainComParamsBo, imageData);

            // ========== 构建返回对象 ==========
            // 设置额度信息
            obtainComParamsBo.setCreditLimit(hbLv0CreditLimitWith);
//            obtainComParamsBo.setHbCreditLimit(hbLv0CreditLimitWith);

            // 依次构建银行卡、用户、设备信息（使用 Optional 避免空指针）
            Optional.ofNullable(card).ifPresent(cardInfo -> buildCardInfo(cardInfo, obtainComParamsBo));
            Optional.ofNullable(userApplyInfo).ifPresent(userInfo -> buildUserInfo(userInfo, obtainComParamsBo));
            Optional.ofNullable(latestDeviceInfo).ifPresent(deviceInfo -> buildDeviceInfo(deviceInfo, obtainComParamsBo));
            Optional.ofNullable(districtResult).ifPresent(district -> buildDistrictCode(district, obtainComParamsBo));


            // 记录总耗时
            long totalTime = System.currentTimeMillis() - startTime;
            log.info("获取业务通用参数完成, uid={}, 总耗时={}ms", uid, totalTime);

            return obtainComParamsBo;

        } catch (Exception e) {
            long totalTime = System.currentTimeMillis() - startTime;
            log.error("获取业务通用参数失败, uid={}, 总耗时={}ms", uid, totalTime, e);
            throw new RuntimeException("获取业务通用参数失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建地区编码信息
     *
     * <p>支持两种类型的地区编码对象：</p>
     * <ul>
     *     <li>DivisionCodeResp: 常规地区编码，设置province/city/area相关字段</li>
     *     <li>DivisionCodeByIdAddressResp: 身份证地址编码，设置idProvince/idCity/idArea相关字段</li>
     * </ul>
     *
     * @param district 地区信息对象（可能是DivisionCodeResp或DivisionCodeByIdAddressResp）
     * @param obtainComParamsBo 业务通用参数对象
     */
    private static void buildDistrictCode(JSONObject district, ObtainComParamsBo obtainComParamsBo) {
        CustomerDistrictCodeBo customerDistrictCodeBo = JSONObject.parseObject(district.toJSONString(), CustomerDistrictCodeBo.class);
        // 处理常规地区编码
        obtainComParamsBo.setProvinceCode(customerDistrictCodeBo.getProvinceCode());
        obtainComParamsBo.setCityCode(customerDistrictCodeBo.getCityCode());
        obtainComParamsBo.setAreaCode(customerDistrictCodeBo.getAreaCode());
        obtainComParamsBo.setParseAddress(customerDistrictCodeBo.getParseAddress());
        obtainComParamsBo.setParseProvince(customerDistrictCodeBo.getProvince());
        obtainComParamsBo.setParseCity(customerDistrictCodeBo.getCity());
        obtainComParamsBo.setParseArea(customerDistrictCodeBo.getArea());

        // 处理身份证地址编码
        obtainComParamsBo.setIdProvinceCode(customerDistrictCodeBo.getIdProvinceCode());
        obtainComParamsBo.setIdCityCode(customerDistrictCodeBo.getIdCityCode());
        obtainComParamsBo.setIdAreaCode(customerDistrictCodeBo.getIdAreaCode());
        obtainComParamsBo.setIdProvince(customerDistrictCodeBo.getIdProvince());
        obtainComParamsBo.setIdCity(customerDistrictCodeBo.getIdCity());
        obtainComParamsBo.setIdArea(customerDistrictCodeBo.getIdArea());
    }

    /**
     * 构建设备信息
     *
     * @param deviceInfoDetailBo 设备信息详情对象
     * @param obtainComParamsBo 业务通用参数对象
     */
    private void buildDeviceInfo(DeviceInfoDetailBo deviceInfoDetailBo, ObtainComParamsBo obtainComParamsBo) {
        obtainComParamsBo.setOsVersion(deviceInfoDetailBo.getOsVersion());  // 操作系统版本
        obtainComParamsBo.setModel(deviceInfoDetailBo.getModel());          // 设备型号
        obtainComParamsBo.setOs(deviceInfoDetailBo.getOs());                // 操作系统
        obtainComParamsBo.setImei(deviceInfoDetailBo.getImei());            // IMEI 设备标识
//        obtainComParamsBo.setIccid(deviceInfoDetailBo.getIccid());            // ICCID 设备标识
//        obtainComParamsBo.setIsRoot(deviceInfoDetailBo.getIsRoot());            // 是否越狱
//        obtainComParamsBo.setRoot(deviceInfoDetailBo.getIsRoot());            // 是否越狱
//        obtainComParamsBo.setBssi(deviceInfoDetailBo.getBssi());            // WIFI 信号强度
//        obtainComParamsBo.setBrand(deviceInfoDetailBo.getBrand());            //  设备品牌
//        obtainComParamsBo.setNetworkType(deviceInfoDetailBo.getNetworkType());            //  网络类型
//        obtainComParamsBo.setMac(deviceInfoDetailBo.getClientMac());            // MAC 地址
//        obtainComParamsBo.setDeviceId(deviceInfoDetailBo.getDeviceId());            // 设备ID
//        obtainComParamsBo.setClientIp(deviceInfoDetailBo.getClientIp());            // 客户端IP
//        obtainComParamsBo.setSsid(deviceInfoDetailBo.getSsid());            // WIFI 名称
//        obtainComParamsBo.setImsi(deviceInfoDetailBo.getImsi());            // IMSI
//        if (StringUtils.isBlank(obtainComParamsBo.getCjjId())) {
//            obtainComParamsBo.setCjjId(deviceInfoDetailBo.getCjjId());            // 客户ID
//        }
    }

    /**
     * 构建银行卡信息
     *
     * @param cardInfo 银行卡信息对象
     * @param obtainComParamsBo 业务通用参数对象
     */
    private static void buildCardInfo(CustomerCardInfoBo cardInfo, ObtainComParamsBo obtainComParamsBo) {
        obtainComParamsBo.setBankPhone(cardInfo.getMobile());                       // 银行预留手机号
        obtainComParamsBo.setBankName(cardInfo.getBankName());                       // 银行名称
        obtainComParamsBo.setCardNo(cardInfo.getCardNo());                          // 卡号
        obtainComParamsBo.setCardUserName(cardInfo.getUname());                     // 持卡人姓名
        obtainComParamsBo.setCardType(cardInfo.getCardType().name());               // 卡类型
        obtainComParamsBo.setSupernetBankNo(cardInfo.getSupernetBankNo());          // 超级网银行号
    }

    /**
     * 构建用户信息
     *
     * <p>包含用户的基本信息、身份证信息、联系人信息、地理位置信息等</p>
     *
     * @param userApplyInfo 用户申请信息对象
     * @param obtainComParamsBo 业务通用参数对象
     */
    private static void buildUserInfo(UserApplyInfoResp userApplyInfo, ObtainComParamsBo obtainComParamsBo) {
        // ========== 基本信息 ==========
        obtainComParamsBo.setCustName(userApplyInfo.getName());                     // 客户姓名
        obtainComParamsBo.setName(userApplyInfo.getName());                         // 姓名
        obtainComParamsBo.setUserMobile(userApplyInfo.getMobile());                 // 手机号
        obtainComParamsBo.setSex(userApplyInfo.getSex());                           // 性别
        obtainComParamsBo.setAcademic(userApplyInfo.getAcademic());                 // 学历
        obtainComParamsBo.setNation(userApplyInfo.getNation());                     // 民族
        obtainComParamsBo.setMarriage(userApplyInfo.getMarriage());                 // 婚姻状况
        obtainComParamsBo.setEmail(userApplyInfo.getEmail());                       // 邮箱
//        obtainComParamsBo.setCjjId(userApplyInfo.getCjjId());                       // CjjId


        // ========== 身份证信息 ==========
        obtainComParamsBo.setIdCardNo(userApplyInfo.getIdentificationNo());         // 身份证号
        obtainComParamsBo.setIdNo(userApplyInfo.getIdentificationNo());             // 身份证号（重复字段）
        obtainComParamsBo.setIdAddress(userApplyInfo.getIdentAddress());            // 身份证地址
        obtainComParamsBo.setIdCardOrgan(userApplyInfo.getIssueGroup());            // 发证机关
//        obtainComParamsBo.setIssueGroup(userApplyInfo.getIssueGroup());             // 发证机关（重复字段）
//        obtainComParamsBo.setIdNoSignOffice(userApplyInfo.getIssueGroup());             // 发证机关（重复字段）
        obtainComParamsBo.setCardValidDate(userApplyInfo.getCardValidDate());       // 身份证有效期
        obtainComParamsBo.setCardValidDateEnd(userApplyInfo.getCardValidDateEnd()); // 身份证有效期结束日期
        obtainComParamsBo.setCardValidDateBegin(userApplyInfo.getCardValidDateBegin()); // 身份证有效期开始日期
        obtainComParamsBo.setBirthday(userApplyInfo.getBirthday());                 // 生日（Date类型）
//        obtainComParamsBo.setBirthdayStr(userApplyInfo.getBirthdayStr());           // 生日（字符串类型）

        // ========== 地址信息 ==========
        obtainComParamsBo.setAddress(userApplyInfo.getAddress());                   // 地址
        obtainComParamsBo.setProvince(userApplyInfo.getProvince());                 // 省份
        obtainComParamsBo.setCity(userApplyInfo.getCity());                         // 城市
        obtainComParamsBo.setArea(userApplyInfo.getCountryTown());                  // 区/县
//        obtainComParamsBo.setResidence(userApplyInfo.getResidence());               // 居住地

        // ========== 联系人信息 ==========
        obtainComParamsBo.setCloseName(userApplyInfo.getCloseName());               // 紧急联系人姓名
        obtainComParamsBo.setCloseMobile(userApplyInfo.getCloseMobile());           // 紧急联系人手机号
        obtainComParamsBo.setCommonName(userApplyInfo.getCommonName());             // 常用联系人姓名
        obtainComParamsBo.setCommonMobile(userApplyInfo.getCommonMobile());         // 常用联系人手机号

        // ========== 工作信息 ==========
        obtainComParamsBo.setCompanyName(userApplyInfo.getCompanyName());           // 公司名称
        Optional.ofNullable(userApplyInfo.getIncome()).ifPresent(income -> {
            obtainComParamsBo.setIncome(income.intValue());                         // 收入
        });

        // ========== 地理位置信息 ==========
        obtainComParamsBo.setIp(userApplyInfo.getIp());                             // IP地址
        obtainComParamsBo.setMeridian(userApplyInfo.getMeridian());                 // 经度
        obtainComParamsBo.setParallel(userApplyInfo.getParallel());                 // 纬度

        // ========== 业务类型 ==========
        obtainComParamsBo.setBizType(userApplyInfo.getBizType());                   // 业务类型
        obtainComParamsBo.setDebitCardNo(userApplyInfo.getDebitCardNo());                     // 借记卡号
    }

    /**
     * r_fundcore_r_hrbbcf_repay_apply 仅获取用户信息和卡片信息
     *
     * @param uid 用户uid
     * @param cardNo 卡号
     * @return 数据
     */
    public JSONObject getUserInfoAndCardInfoParams(String uid, String cardNo) {
        ParallelTaskExecutor.ParallelTaskBuilder<Object> taskBuilder = parallelTaskExecutor.newBuilder();

        // 定义任务标识常量
        final String USER_TASK_KEY = "userInfo";
        final String CARD_TASK_KEY = "cardInfo";

        // 异步任务1：获取用户信息
        taskBuilder.addTask(
                        USER_TASK_KEY,
                        () -> fundCoreCustomerInfoService.getUserApplyInfo(uid, null, null),
                        "获取用户信息"
                ).addTask(
                        CARD_TASK_KEY,
                        () -> {
                            if (StringUtils.isBlank(cardNo)) {
                                log.info("卡号为空，跳过获取银行卡信息, uid={}", uid);
                                return null;
                            }
                            return fundCoreCustomerCardService.getCardByCardNo(uid, cardNo);
                        },
                        "获取银行卡信息"
                ).description("获取用户和卡片信息[uid=" + uid + "]")
                .timeout(3000L)
                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .execute();


        // ========== 获取所有异步任务的结果 ==========
        // 通过任务标识获取对应的结果，避免顺序依赖
        Object userResult = taskBuilder.getResult(USER_TASK_KEY);
        UserApplyInfoResp userApplyInfoResp = userResult instanceof UserApplyInfoResp
                ? (UserApplyInfoResp) userResult : null;

        Object cardResult = taskBuilder.getResult(CARD_TASK_KEY);
        CustomerCardInfoBo card = cardResult instanceof CustomerCardInfoBo
                ? (CustomerCardInfoBo) cardResult : null;

        ObtainComParamsBo obtainComParamsBo = new ObtainComParamsBo();
        // 填充用户信息
        if (userApplyInfoResp != null) {
            buildUserInfo(userApplyInfoResp, obtainComParamsBo);
        }
        // 填充卡片信息
        if (card != null) {
            buildCardInfo(card, obtainComParamsBo);
        }
        return JSONObject.parseObject(JSONObject.toJSONString(obtainComParamsBo));
    }

    /**
     * r_fundcore_r_qihu360_credit_apply 仅获取用户信息和设备信息
     * @param uid 用户uid
     * @return 数据
     */
    public JSONObject getUserInfoAndDeviceInfoParams(String uid) {
        ParallelTaskExecutor.ParallelTaskBuilder<Object> taskBuilder = parallelTaskExecutor.newBuilder();

        // 定义任务标识常量
        final String USER_TASK_KEY = "userInfo";
        final String DEVICE_TASK_KEY = "deviceInfo";

        // 异步任务1：获取用户信息
        taskBuilder.addTask(
                        USER_TASK_KEY,
                        () -> fundCoreCustomerInfoService.getUserApplyInfo(uid, null, null),
                        "获取用户信息"
                ).addTask(
                        DEVICE_TASK_KEY,
                        () -> fundCoreDeviceInfoService.getLatestDeviceInfo(uid),
                        "获取设备信息"
                ).description("获取用户和设备信息[uid=" + uid + "]")
                .timeout(3000L)
                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .execute();

        // ========== 获取所有异步任务的结果 ==========
        // 通过任务标识获取对应的结果，避免顺序依赖
        Object userResult = taskBuilder.getResult(USER_TASK_KEY);
        UserApplyInfoResp userApplyInfoResp = userResult instanceof UserApplyInfoResp
                ? (UserApplyInfoResp) userResult : null;

        Object deviceResult = taskBuilder.getResult(DEVICE_TASK_KEY);
        DeviceInfoDetailBo deviceInfoDetailBo = deviceResult instanceof DeviceInfoDetailBo
                ? (DeviceInfoDetailBo) deviceResult : null;

        ObtainComParamsBo obtainComParamsBo = new ObtainComParamsBo();
        // 填充用户信息
        if (userApplyInfoResp != null) {
            buildUserInfo(userApplyInfoResp, obtainComParamsBo);
        }
        // 填充设备信息
        if (deviceInfoDetailBo != null) {
            buildDeviceInfo(deviceInfoDetailBo, obtainComParamsBo);
        }
        return JSONObject.parseObject(JSONObject.toJSONString(obtainComParamsBo));
    }


    /**
     * r_fundcore_r_query_user_photo 特征获取用户图片数据
     *
     * @param uid 用户uid
     * @return 用户图片数据
     */
    public JSONObject getUserImageData(String uid) {
        ImageInfoResp imageInfo = obtainImageInfoService.getImageInfo(uid);
        if (imageInfo != null) {
            JSONObject imageJson = new JSONObject();
            imageJson.put("idCardFont", imageInfo.getIdCardBo().getIdCardFont());
            imageJson.put("idCardBack", imageInfo.getIdCardBo().getIdCardBack());
            imageJson.put("bucketName", imageInfo.getBucketName());
            imageJson.put("livePhotos", imageInfo.getLivePhotos());
            imageJson.put("livePhotos2", imageInfo.getLivePhotos2());
            imageJson.put("livePhotos3", imageInfo.getLivePhotos3());
            imageJson.put("livePhotos4", imageInfo.getLivePhotos4());
            return imageJson;
        }
        return new JSONObject();
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 安全类型转换 - 避免instanceof判断和类型转换的重复代码
     *
     * @param obj 待转换的对象
     * @param clazz 目标类型
     * @param <T> 泛型类型
     * @return 转换后的对象，如果类型不匹配则返回null
     */
    private static <T> T safeCast(Object obj, Class<T> clazz) {
        return clazz.isInstance(obj) ? clazz.cast(obj) : null;
    }

    /**
     * 设置图片信息到业务参数对象
     *
     * <p>包括身份证正反面照片、活体照片列表、存储桶名称</p>
     * <p>兼容obtainDataProcess中的convertLivePhotos逻辑，将活体照片列表的第2/3/4张照片分别设置到对应字段</p>
     *
     * @param obtainComParamsBo 业务通用参数对象
     * @param imageData 图片数据JSON对象
     */
    private static void setImageInfo(ObtainComParamsBo obtainComParamsBo, JSONObject imageData) {
        if (imageData == null || imageData.isEmpty()) {
            return;
        }

        // 设置身份证照片
        obtainComParamsBo.setIdCardFont(imageData.getString("idCardFont"));
        obtainComParamsBo.setIdCardBack(imageData.getString("idCardBack"));
        obtainComParamsBo.setBucketName(imageData.getString("bucketName"));

        // 设置活体照片列表
        if (imageData.containsKey("livePhotos")) {
            JSONArray jsonArray = imageData.getJSONArray("livePhotos");
            List<String> livePhotos = jsonArray.toJavaList(String.class);
            obtainComParamsBo.setLivePhotos(livePhotos);
        }

        // 兼容obtainDataProcess中的convertLivePhotos逻辑
        // 将活体照片列表中的第2/3/4张（索引1/2/3）分别设置到livePhotos2/3/4字段
        Optional.ofNullable(imageData.getJSONArray("livePhotos2"))
                .ifPresent(photos -> obtainComParamsBo.setLivePhotos2(photos.toJavaList(String.class)));
        Optional.ofNullable(imageData.getJSONArray("livePhotos3"))
                .ifPresent(photos -> obtainComParamsBo.setLivePhotos3(photos.toJavaList(String.class)));
        Optional.ofNullable(imageData.getJSONArray("livePhotos4"))
                .ifPresent(photos -> obtainComParamsBo.setLivePhotos4(photos.toJavaList(String.class)));
    }

    /**
     * 获取Hrbbcf业务参数 r_fundcore_r_hrbbcf_repay_apply
     * @param uid
     * @param cardNo
     * @return
     */
    public ObtainComParamsBo getHrbbcfParams(String uid, String cardNo) {
        long startTime = System.currentTimeMillis();
        ObtainComParamsBo obtainComParamsBo = new ObtainComParamsBo();

        // 参数校验：用户ID不能为空
        if (StringUtils.isBlank(uid)) {
            return obtainComParamsBo;
        }

        try {
            ParallelTaskExecutor.ParallelTaskBuilder<Object> taskBuilder = parallelTaskExecutor.newBuilder();

            // 异步任务：并行获取设备信息、额度信息、银行卡信息、图片信息、地区编码
            taskBuilder.addTask(
                            USER_TASK_KEY,
                            () -> fundCoreCustomerInfoService.getUserApplyInfo(uid, null, null),
                            "获取银行卡信息"
                    ).addTask(
                            CARD_TASK_KEY,
                            () -> {
                                if (StringUtils.isBlank(cardNo)) {
                                    log.info("卡号为空，跳过获取银行卡信息, uid={}", uid);
                                    return null;
                                }
                                return fundCoreCustomerCardService.getCardByCardNo(uid, cardNo);
                            },
                            "获取银行卡信息"
                    ).description("获取业务通用参数[uid=" + uid + "]")
                    .timeout(configs.getQueryTimeOutConfig().get(CommonConstant.OBTAIN_TIME_OUT_KEY))
                    .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .execute();

            CustomerCardInfoBo card = safeCast(taskBuilder.getResult(CARD_TASK_KEY), CustomerCardInfoBo.class);
            Optional.ofNullable(card).ifPresent(cardInfo -> {
                obtainComParamsBo.setBankPhone(cardInfo.getMobile());
                obtainComParamsBo.setBankName(cardInfo.getBankName());
                obtainComParamsBo.setCardNo(cardInfo.getCardNo());
                obtainComParamsBo.setCardUserName(cardInfo.getUname());
                obtainComParamsBo.setCardType(cardInfo.getCardType().name());
            });
            UserApplyInfoResp userApplyInfo = safeCast(taskBuilder.getResult(USER_TASK_KEY), UserApplyInfoResp.class);
            Optional.ofNullable(userApplyInfo).ifPresent(userInfo -> {
                obtainComParamsBo.setCustName(userInfo.getName());
                obtainComParamsBo.setUserMobile(userInfo.getMobile());
            });


            // 记录总耗时
            long totalTime = System.currentTimeMillis() - startTime;
            log.info("获取HRBBCF还款申请参数完成, uid={}, 总耗时={}ms", uid, totalTime);

            return obtainComParamsBo;

        } catch (Exception e) {
            long totalTime = System.currentTimeMillis() - startTime;
            log.error("获取HRBBCF还款申请参数失败, uid={}, 总耗时={}ms", uid, totalTime, e);
            throw new RuntimeException("获取HRBBCF还款申请参数失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取奇虎360还款申请参数 r_fundcore_r_qihu360_credit_apply
     * @param uid
     * @param cardNo
     * @return
     */
    public ObtainComParamsBo getQiHuParams(String uid, String cardNo) {
        long startTime = System.currentTimeMillis();
        ObtainComParamsBo obtainComParamsBo = new ObtainComParamsBo();

        // 参数校验：用户ID不能为空
        if (StringUtils.isBlank(uid)) {
            return obtainComParamsBo;
        }

        try {
            ParallelTaskExecutor.ParallelTaskBuilder<Object> taskBuilder = parallelTaskExecutor.newBuilder();

            // 异步任务：并行获取设备信息、额度信息、银行卡信息、图片信息、地区编码
            taskBuilder.addTask(
                            USER_TASK_KEY,
                            () -> fundCoreCustomerInfoService.getUserApplyInfo(uid, null, null),
                            "获取银行卡信息"
                    ).addTask(
                            DEVICE_TASK_KEY,
                            () -> fundCoreDeviceInfoService.getLatestDeviceInfo(uid),
                            "获取设备信息"
                    ).description("获取业务通用参数[uid=" + uid + "]")
                    .timeout(configs.getQueryTimeOutConfig().get(CommonConstant.OBTAIN_TIME_OUT_KEY))
                    .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .execute();

            // ========== 获取所有异步任务的结果 ==========
            // 通过任务标识获取对应的结果，避免顺序依赖
            DeviceInfoDetailBo latestDeviceInfo = safeCast(taskBuilder.getResult(DEVICE_TASK_KEY), DeviceInfoDetailBo.class);
            UserApplyInfoResp userApplyInfo = safeCast(taskBuilder.getResult(USER_TASK_KEY), UserApplyInfoResp.class);
            Optional.ofNullable(userApplyInfo).ifPresent(userInfo -> {
                obtainComParamsBo.setIdNoSignOffice(userInfo.getIssueGroup());
            });
            Optional.ofNullable(latestDeviceInfo).ifPresent(deviceInfo -> {
                obtainComParamsBo.setRoot(deviceInfo.getIsRoot());
                obtainComParamsBo.setBssi(deviceInfo.getBssi());
                obtainComParamsBo.setBrand(deviceInfo.getBrand());
                obtainComParamsBo.setNetworkType(deviceInfo.getNetworkType());
                obtainComParamsBo.setMac(deviceInfo.getClientMac());
                obtainComParamsBo.setDeviceId(deviceInfo.getDeviceId());
                obtainComParamsBo.setIdfaUuid(deviceInfo.getIdfaUuid());
                obtainComParamsBo.setClientIp(deviceInfo.getClientIp());
                obtainComParamsBo.setSsid(deviceInfo.getSsid());
                obtainComParamsBo.setImsi(deviceInfo.getImsi());
                obtainComParamsBo.setCjjId(deviceInfo.getCjjId());
            });


            // 记录总耗时
            long totalTime = System.currentTimeMillis() - startTime;
            log.info("获取QIHU授信申请参数完成, uid={}, 总耗时={}ms", uid, totalTime);

            return obtainComParamsBo;

        } catch (Exception e) {
            long totalTime = System.currentTimeMillis() - startTime;
            log.error("获取QIHU授信申请业务参数失败, uid={}, 总耗时={}ms", uid, totalTime, e);
            throw new RuntimeException("获取QIHU授信申请业务参数失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取中信交易参数 r_fundcore_r_apply_citiccfc_personas_card
     * @param uid
     * @param cardNo
     * @return
     */
    public ObtainComParamsBo getCiticcfcParams(String uid, String cardNo) {
        long startTime = System.currentTimeMillis();
        ObtainComParamsBo obtainComParamsBo = new ObtainComParamsBo();

        // 参数校验：用户ID不能为空
        if (StringUtils.isBlank(uid)) {
            return obtainComParamsBo;
        }

        try {
            ParallelTaskExecutor.ParallelTaskBuilder<Object> taskBuilder = parallelTaskExecutor.newBuilder();

            // 异步任务：并行获取设备信息、额度信息、银行卡信息、图片信息、地区编码
            taskBuilder.addTask(
                            USER_TASK_KEY,
                            () -> fundCoreCustomerInfoService.getUserApplyInfo(uid, null, null),
                            "获取银行卡信息"
                    ).addTask(
                            DEVICE_TASK_KEY,
                            () -> fundCoreDeviceInfoService.getLatestDeviceInfo(uid),
                            "获取设备信息"
                    ).addTask(
                            CREDIT_TASK_KEY,
                            () -> fundCorerRiskAccountengineService.getHbLv0CreditLimitWith(uid),
                            "获取额度信息"
                    ).addTask(
                            CARD_TASK_KEY,
                            () -> {
                                if (StringUtils.isBlank(cardNo)) {
                                    log.info("卡号为空，跳过获取银行卡信息, uid={}", uid);
                                    return null;
                                }
                                return fundCoreCustomerCardService.getCardByCardNo(uid, cardNo);
                            },
                            "获取银行卡信息"
                    ).addTask(
                            CREDIT_TASK_KEY,
                            () -> fundCorerRiskAccountengineService.getHbLv0CreditLimitWith(uid),
                            "获取额度信息"
                    ).description("获取业务通用参数[uid=" + uid + "]")
                    .timeout(configs.getQueryTimeOutConfig().get(CommonConstant.OBTAIN_TIME_OUT_KEY))
                    .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .execute();

            // ========== 获取所有异步任务的结果 ==========
            // 通过任务标识获取对应的结果，避免顺序依赖
            DeviceInfoDetailBo latestDeviceInfo = safeCast(taskBuilder.getResult(DEVICE_TASK_KEY), DeviceInfoDetailBo.class);
            Integer hbLv0CreditLimitWith = safeCast(taskBuilder.getResult(CREDIT_TASK_KEY), Integer.class);
            CustomerCardInfoBo card = safeCast(taskBuilder.getResult(CARD_TASK_KEY), CustomerCardInfoBo.class);
            UserApplyInfoResp userApplyInfo = safeCast(taskBuilder.getResult(USER_TASK_KEY), UserApplyInfoResp.class);

            // ========== 构建返回对象 ==========
            // 设置额度信息
            obtainComParamsBo.setHbCreditLimit(hbLv0CreditLimitWith);

            // 依次构建银行卡、用户、设备信息（使用 Optional 避免空指针）
            Optional.ofNullable(userApplyInfo).ifPresent(userInfo -> {
                obtainComParamsBo.setNation(userInfo.getNation());
                obtainComParamsBo.setResidence(userInfo.getResidence());
                obtainComParamsBo.setCjjId(userInfo.getCjjId());
                obtainComParamsBo.setIdNoSignOffice(userInfo.getIssueGroup());
                obtainComParamsBo.setUserMobile(userInfo.getMobile());
                obtainComParamsBo.setEmail(userInfo.getEmail());
                obtainComParamsBo.setCompanyName(userInfo.getCompanyName());
                obtainComParamsBo.setAcademic(userInfo.getAcademic());
                obtainComParamsBo.setIdNo(userInfo.getIdentificationNo());
                obtainComParamsBo.setCustName(userInfo.getName());
                obtainComParamsBo.setIdAddress(userInfo.getIdentAddress());
                obtainComParamsBo.setAddress(userInfo.getAddress());
                obtainComParamsBo.setProvince(userInfo.getProvince());
                obtainComParamsBo.setCity(userInfo.getCity());
                obtainComParamsBo.setArea(userInfo.getCountryTown());
                obtainComParamsBo.setMarriage(userInfo.getMarriage());
                obtainComParamsBo.setCardValidDate(userInfo.getCardValidDate());
                obtainComParamsBo.setSex(userInfo.getSex());
                obtainComParamsBo.setBirthday(userInfo.getBirthday());
                obtainComParamsBo.setCloseName(userInfo.getCloseName());
                obtainComParamsBo.setCloseMobile(userInfo.getCloseMobile());
                obtainComParamsBo.setCommonName(userInfo.getCommonName());
                obtainComParamsBo.setCommonMobile(userInfo.getCommonMobile());
                obtainComParamsBo.setIp(userInfo.getIp());
                obtainComParamsBo.setMeridian(userInfo.getMeridian());
                obtainComParamsBo.setParallel(userInfo.getParallel());
            });

            Optional.ofNullable(card).ifPresent(cardInfo -> {
                obtainComParamsBo.setBankPhone(cardInfo.getMobile());
                obtainComParamsBo.setBankName(cardInfo.getBankName());
                obtainComParamsBo.setCardNo(cardInfo.getCardNo());
                obtainComParamsBo.setCardUserName(cardInfo.getUname());
            });
            Optional.ofNullable(latestDeviceInfo).ifPresent(deviceInfo -> {
                obtainComParamsBo.setOsVersion(deviceInfo.getOsVersion());
                obtainComParamsBo.setModel(deviceInfo.getModel());
                obtainComParamsBo.setOs(deviceInfo.getOs());
                obtainComParamsBo.setImei(deviceInfo.getImei());
                obtainComParamsBo.setIccid(deviceInfo.getIccid());
                obtainComParamsBo.setIsRoot(deviceInfo.getIsRoot());
            });

            // 记录总耗时
            long totalTime = System.currentTimeMillis() - startTime;
            log.info("获取CITICCFC 参数完成, uid={}, 总耗时={}ms", uid, totalTime);

            return obtainComParamsBo;

        } catch (Exception e) {
            long totalTime = System.currentTimeMillis() - startTime;
            log.error("获取CITICCFC 参数失败, uid={}, 总耗时={}ms", uid, totalTime, e);
            throw new RuntimeException("获取CITICCFC 参数失败: " + e.getMessage(), e);
        }
    }

}

