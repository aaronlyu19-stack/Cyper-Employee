package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.customercenter.base.constants.GlobalConstants;
import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.req.customer.CustomerQueryReq;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.base.util.IdCardUtil;
import cn.caijiajia.customercenter.base.util.ObjectCheckUtils;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.customer.configuration.CustomerSwitchConfigs;
import cn.caijiajia.customercenter.customer.feignclient.UserFeignForCustomerCenterClient;
import cn.caijiajia.customercenter.customer.po.CustomerChangeLog;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.customercenter.customer.service.impl.CustomerChannelServiceImpl;
import cn.caijiajia.customercenter.operation.bo.QueryTreeBo;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.enums.ChangeLogFilterEnum;
import cn.caijiajia.customercenter.operation.enums.CustomerViewAttributeEnum;
import cn.caijiajia.customercenter.operation.enums.OperationTypeEnum;
import cn.caijiajia.customercenter.operation.service.maskRule.DataMaskUtils;
import cn.caijiajia.customercenter.operation.service.viewPage.*;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.enums.TemplateTypeEnum;
import cn.caijiajia.customeroperation.common.req.MainInfoViewChangeLogReq;
import cn.caijiajia.customeroperation.common.resp.*;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.user.common.channeluser.resp.ChannelUserResp;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.ChannelUserFeignClient;
import cn.caijiajia.user.feignclient.UserFeignClient;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jayway.jsonpath.JsonPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.base.constants.CustomerCenterToBConstants.*;


/**
 * 功能描述：客户信息基本视图
 *
 * @author 刘豪
 * @date 2024/6/21 16:00
 */

@Service
@Slf4j
public class CustomerViewService {
    public static final String REAL_YES = "已实名";
    public static final String REAL_NO = "未实名";
    public static final String DEFAULT_ERROR = "系统出错";

    @Autowired
    private CustomerSwitchConfigs customerSwitchConfigs;


    @Value("${feign.user.name:user}")
    private String feignName;

    @Autowired
    private UserFeignClient userFeignClient;
    @Resource
    private MainInfoChangeLogService mainInfoChangeLogs;
    @Resource
    private ICustomerService customerService;
    @Resource
    private CustomerChannelServiceImpl customerChannelService;
    @Resource
    private CustomerCenterOperationConfigs customerCenterOperationConfigs;
    @Resource
    private CustomerSnapshotService customerSnapshotService;
    @Resource
    private ApplycenterFeignClient applyCenterFeignClient;
    @Resource
    private UserOperationLogService userOperationLogService;
    @Resource
    private CardService cardService;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private UserFeignForCustomerCenterClient userFeignForCustomerCenterClient;

    @Resource
    private ChannelUserFeignClient channelUserFeignClient;

    @Resource
    private BasicViewPage basicViewPage;

    @Resource
    private IdCardViewPage idCardViewPage;

    @Resource
    private CardViewPage cardViewPage;

    @Resource
    private ContactViewPage contactViewPage;

    @Resource
    private AddressViewPage addressViewPage;

    /**
     * 获取所有视图页面列表
     *
     * @return 所有视图页面的列表
     */
    private List<ICustomerViewPage> getAllViewPages() {
        return Arrays.asList(basicViewPage, idCardViewPage, cardViewPage, contactViewPage, addressViewPage);
    }

    /**
     * 根据视图类型获取对应的视图页面
     *
     * @param viewType 视图类型(不区分大小写)
     * @return 对应的视图页面，如果不存在则返回 null
     */
    private ICustomerViewPage getViewPageByType(String viewType) {
        if (StringUtils.isBlank(viewType)) {
            return null;
        }

        return getAllViewPages().stream()
                .filter(viewPage -> viewPage.getViewType().equalsIgnoreCase(viewType))
                .findFirst()
                .orElse(null);
    }

    /**
     * 根据用户标识符查询客户的主要信息视图。
     * 此方法封装了查询逻辑，将用户的各种标识符作为输入，通过调用客户服务层，
     * 获取客户的详细信息，并将其转换为客户主要信息视图响应对象。
     *
     * 支持的视图类型（viewType参数）：
     * - BASIC - 基本信息（九要素）
     * - ID_CARD - 身份证详细信息
     * - CARD - 银行卡信息
     * - CONTACT - 联系人信息
     * - ADDRESS - 地址信息
     * - ALL 或 空 - 返回所有视图
     *
     * @param uid             用户唯一标识，可以是系统内部的用户ID，或者其他系统的用户标识符。
     * @param loginMobile     用户的登录手机号，用于识别用户。
     * @param customerNo      客户编号，系统内部标识客户的身份。
     * @param certificateNo   用户的证件号码，用于确认用户的法定身份。
     * @param certificateType 用户证件类型，如身份证、护照等。
     * @param viewType        视图类型，指定返回的客户信息维度。支持：BASIC、ID_CARD、CARD、CONTACT、ADDRESS、ALL。
     *                        如果为空或"ALL"，返回所有视图；如果指定单个类型，只返回对应的视图。
     * @return 返回查询到的客户主要信息视图响应对象列表。
     */
    public List<CustomerMainInfoViewResp> queryCustomerMainInfoView(String uid,
                                                                    String loginMobile,
                                                                    String customerNo,
                                                                    String certificateNo,
                                                                    String certificateType,
                                                                    String viewType) {

        // 1. check 请求
        CustomerQueryReq customerQueryReq = buildQueryReq(uid, loginMobile, customerNo, certificateNo, certificateType);
        CustomerInfoDto customerInfoDto = customerService.findCustomer(customerQueryReq);
        checkCustomer(certificateNo, certificateType, uid, customerNo, customerInfoDto);

        // 获取渠道信息
        List<CustomerChannelInfo> channels = customerChannelService.channelInfoList(customerInfoDto.getUid());

        //2. 构建视图列表
        CustomerMainDto customerMainDto = customerInfoDto.getCustomerMainDto();
        CustomerMainInfoViewResp customerMainInfoViewResp = CustomerMainInfoViewResp.builder()
                .uid(customerInfoDto.getUid())
                .customerNo(customerMainDto.getCustomerNo())
                .mobile(DataMaskUtils.maskPhone(customerMainDto.getLatestMobile()))
                .realname(Boolean.TRUE.equals(customerMainDto.getRealname()) ? REAL_YES : REAL_NO)
                .status(CustomerStatusEnum.getDesc(customerMainDto))
                .createdAt(customerMainDto.getCreatedAt())
                .channels(geltChanneList(channels))
                .realnameTime(customerMainDto.getRealnameTime())
                .build();
        List<CustomerMainInfoViewResp> viewList;
        // 判断是否返回所有视图
        if (StringUtils.isBlank(viewType) || GlobalConstants.ALL.equalsIgnoreCase(viewType)) {
            // 返回所有视图
            getAllViewPages().forEach(viewPage -> buildViewResp(customerInfoDto, viewPage, customerMainInfoViewResp));
            viewList=Collections.singletonList(customerMainInfoViewResp);

        } else {
            // 返回指定的视图
            ICustomerViewPage viewPage = getViewPageByType(viewType);

            if (viewPage == null) {
                String supportedTypes = getAllViewPages().stream()
                        .map(ICustomerViewPage::getViewType)
                        .collect(Collectors.joining(", "));
                log.error("不支持的视图类型：{}，支持的类型：{}", viewType, supportedTypes);
                ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_INPUT_INVALID_ERROR,
                        "不支持的视图类型：" + viewType + "，支持的类型：" + supportedTypes);
            }

            viewList = Collections.singletonList(buildViewResp(customerInfoDto, viewPage, customerMainInfoViewResp));
        }

        // 3. 记录访问日志：信安要求
        userOperationLogService.createUserOperationLog(customerInfoDto.getUid(), customerInfoDto.getCustomerNo(),
                OperationTypeEnum.QUERY.name(), TemplateTypeEnum.BASIC.name(),
                JSON.toJSONString(viewList), null);

        // 返回视图列表
        return viewList;
    }

    /**
     * 根据用户标识符查询客户的主要信息脱敏。
     *
     * @param uid             用户唯一标识，可以是系统内部的用户ID，或者其他系统的用户标识符。
     * @param loginMobile     用户的登录手机号，用于识别用户。
     * @param customerNo      客户编号，系统内部标识客户的身份。
     * @param certificateNo   用户的证件号码，用于确认用户的法定身份。
     * @param certificateType 用户证件类型，如身份证、护照等。
     * @return 返回查询到的客户主要信息视图响应对象，如果未查询到客户信息，则返回null。
     */
    public CustomerInfoMaskResp queryCustomerMask(String uid,
                                                  String loginMobile,
                                                  String customerNo,
                                                  String certificateNo,
                                                  String certificateType) {
        // 获取查询客户信息请求
        CustomerQueryReq customerQueryReq = buildQueryReq(uid, loginMobile, customerNo, certificateNo, certificateType);
        // 调用客户服务层，根据查询请求获取客户信息。
        CustomerInfoDto customerInfoDto = customerService.findCustomer(customerQueryReq);
        checkCustomer(certificateNo, certificateType, uid, customerNo, customerInfoDto);
        // 获取客户卡信息
        List<CardWrapperResp> cards = cardService.getCardByUid(customerInfoDto.getUid(), customerInfoDto.getCustomerNo(), null, Arrays.asList(CardTypeEnum.DEBIT.name()), true , true);
        CustomerInfoMaskResp customerInfoMaskResp = buildCustomerInfoMaskResp(customerInfoDto, cards);
        //记录访问日志：信安要求
        userOperationLogService.createUserOperationLog(customerInfoDto.getUid(), customerInfoDto.getCustomerNo(),
                OperationTypeEnum.QUERY.name(), TemplateTypeEnum.BASIC.name(),
                JSON.toJSONString(customerInfoMaskResp),null);

        // 根据查询到的客户信息，构建并返回客户主要信息视图响应对象。
        return customerInfoMaskResp;
    }

    /**
     * 查询客户信息结果与入参是否一致
     */
    private static void checkCustomer(String certificateNo, String certificationType,
                                      String uid, String customerNo, CustomerInfoDto customerInfoDto) {
        if (customerInfoDto == null) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_NOT_EXIST);
        }
        if (customerInfoDto.getCustomerMainDto() == null) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_NOT_EXIST);
        }
        if(StringUtils.isNotBlank(certificationType)&& !certificationType.equals(customerInfoDto.getCustomerMainDto().getCertificateType())){
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_INPUT_CERTIFICATETYPE_INVALID_ERROR);
        }
        if(StringUtils.isNotBlank(certificateNo) && !certificateNo.equals(customerInfoDto.getCustomerMainDto().getCertificateNo())){
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_INPUT_CERTIFICATENO_INVALID_ERROR);
        }
        if(StringUtils.isNotBlank(uid) &&!uid.equals(customerInfoDto.getUid())){
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_INPUT_UID_INVALID_ERROR);
        }
        if(StringUtils.isNotBlank(customerNo) && !customerNo.equals(customerInfoDto.getCustomerNo())){
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_INPUT_CUSTOMERNO_INVALID_ERROR);
        }
    }

    /**
     * 根据客户信息DTO和指定的ViewPage构建客户主信息视图响应对象。
     *
     * @param customerInfoDto 客户信息的数据传输对象，包含客户的主要信息和其他详细信息。
     * @param viewPage        具体的ViewPage实现类
     * @return 返回构建的客户主信息视图响应对象
     */
    private CustomerMainInfoViewResp buildViewResp(CustomerInfoDto customerInfoDto,
                                                   ICustomerViewPage viewPage,
                                                   CustomerMainInfoViewResp customerMainInfoViewResp) {
        if (customerInfoDto == null) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_NOT_EXIST);
        }

        // 使用指定的ViewPage构建视图数据
        viewPage.buildViewData(customerMainInfoViewResp,customerInfoDto);
        return customerMainInfoViewResp;


    }

    /**
     * 根据客户信息DTO构建客户主信息视图响应对象。
     *
     * @deprecated 使用 buildViewResp 替代
     * @param customerInfoDto 客户信息的数据传输对象，包含客户的主要信息和其他详细信息。
     * @return 返回构建的客户主信息视图响应对象，该对象封装了客户的主要展示信息。
     */
    @Deprecated
    private CustomerMainInfoViewResp buildCustomerMainInfoViewResp(CustomerInfoDto customerInfoDto,
                                                                   List<CustomerChannelInfo> channels) {
        if (customerInfoDto == null) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_NOT_EXIST);
        }
        CustomerMainDto customerMainDto = customerInfoDto.getCustomerMainDto();
        return CustomerMainInfoViewResp.builder()
                .uid(customerInfoDto.getUid())
                .customerNo(customerMainDto.getCustomerNo())
                .realname(Boolean.TRUE.equals(customerMainDto.getRealname()) ? REAL_YES : REAL_NO)
                .status(CustomerStatusEnum.getDesc(customerMainDto))
                .createdAt(customerMainDto.getCreatedAt())
                .channels(geltChanneList(channels))
                .realnameTime(customerMainDto.getRealnameTime())
                .basicInfo(buildCommonLabelData(customerMainDto))
                .build();
    }

    /**
     * 根据客户信息DTO构建客户主信息视图响应对象。
     *
     * @param customerInfoDto 客户信息的数据传输对象，包含客户的主要信息和其他详细信息。
     * @return 返回构建的客户主信息视图响应对象，该对象封装了客户的主要展示信息。
     */
    private CustomerInfoMaskResp buildCustomerInfoMaskResp(CustomerInfoDto customerInfoDto,
                                                           List<CardWrapperResp> cards) {
        if (customerInfoDto == null) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_NOT_EXIST);
        }
        CardVo cardVo = null;
        CustomerMainDto customerMainDto = customerInfoDto.getCustomerMainDto();
        CustomerInfoMaskResp resp = new  CustomerInfoMaskResp();
        modelMapper.map(customerMainDto, resp);
        if (CollectionUtils.isNotEmpty(cards)) {
            // 获取最新的卡信息
            Optional<CardVo> cardVoOptional = cards.stream().map(CardWrapperResp::getCardVo).max(Comparator.comparing(CardVo::getCreatedAt));
            if (cardVoOptional.isPresent()) {
                cardVo = cardVoOptional.get();
            }
            // 获取卡信息
            List<CardMaskDto> dtoList = cards.stream().map(x -> modelMapper.map(x.getCardVo(), CardMaskDto.class))
                        .sorted(Comparator.comparing(CardMaskDto::getUpdatedAt).reversed())
                        .collect(Collectors.toList());
            resp.setCardMaskDtos(dtoList);
        }
        if (cardVo != null) {
            resp.setLastCreditCardNo(cardVo.getCardNo());
        }
        // 设置生日
        if (StringUtils.isBlank(resp.getBirthday()) && StringUtils.isNotBlank(resp.getCertificateNo())) {
            resp.setBirthday(dateStrConvertDefaultNull(IdCardUtil.getBirthByIdCardNo(resp.getCertificateNo()), DateStyle.YYYY_MM_DD));
        }
        // 设置年龄
        resp.setAge(IdCardUtil.getAgeByIdCardNo(resp.getCertificateNo()));
        // 数据脱敏
        dataMask(resp);
        return resp;
    }

    /**
     * 对客户信息进行脱敏处理。
     *
     * @param resp 客户信息脱敏对象
     */
    private void dataMask(CustomerInfoMaskResp resp) {
        if (resp == null) {
            return;
        }
        resp.setCertificateNo(DataMaskUtils.maskCertificateNo(resp.getCertificateNo()));
        resp.setLatestMobile(DataMaskUtils.maskPhone(resp.getLatestMobile()));
        resp.setName(DataMaskUtils.maskName(resp.getName()));
        resp.setEmail(DataMaskUtils.maskEmail(resp.getEmail()));
        resp.setLastCreditCardNo(DataMaskUtils.maskBankCard(resp.getLastCreditCardNo()));
        resp.setIdentificationAddress(DataMaskUtils.maskAddress(resp.getIdentificationAddress()));
        resp.setLatestDetailAddress(DataMaskUtils.maskAddress(resp.getLatestDetailAddress()));
        if (CollectionUtils.isNotEmpty(resp.getCardMaskDtos())) {
            resp.getCardMaskDtos().forEach(x -> {
                x.setCardNo(DataMaskUtils.maskBankCard(x.getCardNo()));
            });
        }
    }

    /**
     * 获取渠道名称列表
     *
     * @param channels 渠道信息
     * @return 渠道名称列表
     */
    public List<String> geltChanneList(List<CustomerChannelInfo> channels) {
        if (CollectionUtils.isEmpty(channels)) {
            return Lists.newArrayList();
        }

        return channels.stream().map(e -> {
            String channelName = applyCenterFeignClient.queryChannelName(e.getChannel());
            if (StringUtils.isBlank(channelName)) {
                return e.getChannel();
            }
            return channelName;
        }).collect(Collectors.toList());

    }

    /**
     * 根据客户主数据构建通用标签数据列表。
     * 该方法通过遍历MainInfoViewAttributeEnum枚举，根据枚举中的配置，从客户主数据中提取信息，构建通用标签数据对象。
     * 通用标签数据对象包含了标签的名称、敏感性标记以及标签的值。
     *
     * @param customerMainDto 客户主数据对象，包含了客户的基本信息。
     * @return 返回一个通用标签数据列表，列表中的每个元素代表了一个客户信息的标签。
     */
    private List<CommonLabelData> buildCommonLabelData(CustomerMainDto customerMainDto) {
        // 将客户主数据对象转换为Map，方便后续通过键值对的方式获取数据。
        Map<String, Object> customerMap = BeanUtil.beanToMap(customerMainDto);
        List<CommonLabelData> commonLabelDataList = Lists.newArrayList();

        // 遍历MainInfoViewAttributeEnum枚举，该枚举定义了客户信息的展示属性。
        for (CustomerViewAttributeEnum customerViewAttributeEnum : CustomerViewAttributeEnum.values()) {
            // 仅处理类型为BASIC的枚举值，这些枚举值代表了基础信息类型的标签。
            if (customerViewAttributeEnum.getType().equals(TemplateTypeEnum.BASIC)) {
                CommonLabelData commonLabelData = new CommonLabelData();
                // 设置标签的名称和敏感性标记。
                commonLabelData.setLabel(customerViewAttributeEnum.getDesc());
                try {
                    commonLabelData.setValue(getCommonLabelValue(customerViewAttributeEnum, customerMap));
                } catch (Exception e) {
                    // 如果在获取值的过程中发生了异常，则记录错误日志，并将标签的值设置为破折号。
                    log.error("获取视图数据有误", e);
                    commonLabelData.setValue(GlobalConstants.HYPHEN);
                }
                commonLabelDataList.add(commonLabelData);
            }
        }
        return commonLabelDataList;
    }

    /**
     * 获取取值
     * <p>
     * 此方法会从map中获取值，如果需要脱敏则会进行脱敏操作
     *
     * @param customerViewAttributeEnum 字段枚举。
     * @param customerMap               原始变更数据
     * @return 页面展示的最终值，有可能为脱敏数据
     */
    private String getCommonLabelValue(CustomerViewAttributeEnum customerViewAttributeEnum,
                                       Map<String, Object> customerMap) {
        // 如果不需要脱敏，则直接返回原始输入
        // 如果枚举中定义了mapKey，则直接从customerMap中获取对应值；否则，通过应用handlerValue函数来获取值。
        String value;
        if (customerViewAttributeEnum.getMapKey() != null) {
            value = customerMap.get(customerViewAttributeEnum.getCode()).toString();
        } else {
            value = customerViewAttributeEnum.getFilterValue().apply(customerMap);
        }
        // 如果脱敏函数为null，则同样返回原始输入
        if (customerViewAttributeEnum.getMaskValue() == null) {
            return value;
        }
        // 应用脱敏函数并返回处理后的结果
        return customerViewAttributeEnum.getMaskValue().apply(value);
    }

    /**
     * 根据用户信息构建客户查询请求。
     * <p>
     * 此方法用于组装查询客户信息的请求对象，根据传入的参数可能通过手机号从外部服务获取用户信息，
     * 并验证用户信息的准确性，最后构建并返回客户查询请求对象。
     *
     * @param uid             用户唯一标识，如果已知，可以用于验证用户信息的准确性。
     * @param loginMobile     用户登录的手机号，可用于从外部服务获取用户信息。
     * @param customerNo      客户编号，可选参数，用于直接指定客户编号。
     * @param certificateNo   客户证件号码，可选参数，用于指定客户的证件号码。
     * @param certificateType 客户证件类型，可选参数，用于指定客户的证件类型。
     * @return 构建的客户查询请求对象，如果手机号对应的用户信息不存在，则返回null。
     */
    private CustomerQueryReq buildQueryReq(String uid,
                                           String loginMobile,
                                           String customerNo,
                                           String certificateNo,
                                           String certificateType) {
        // 如果手机号不为空，尝试通过手机号获取用户信息
        if (StringUtils.isNotBlank(loginMobile)) {
            // 查询客户信息
            UserVo userVo = getUserVo(uid, loginMobile);
            // 如果uid已知，检查传入的uid与查询到的用户uid是否一致
            if (StringUtils.isNotBlank(uid)) {
                // 如果不一致，抛出异常
                if (!uid.equals(userVo.getUid())) {
                    ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_INPUT_INVALID_ERROR);
                }
            }
            uid = userVo.getUid();
        }
        HashSet<CustomerInfoType> querySet = new HashSet<>();
        querySet.add(CustomerInfoType.MAIN_INFO);
        querySet.add(CustomerInfoType.ADDRESS_INFO);
        // 构建客户查询请求对象，包括已知的uid、客户编号、证件号码和推断的证件类型
        return CustomerQueryReq.builder()
                .uid(uid)
                .customerNo(customerNo)
                .certificateNo(certificateNo)
                .certificateType(CertificateType.getByDesc(certificateType))
                .customerInfoTypeSet(querySet)
                .build();
    }

    /**
     * 获取用户信息
     *
     * @param uid           用户唯一标识
     * @param loginMobile   用户登录的手机号
     * @return 用户信息
     */
    private UserVo getUserVo(String uid, String loginMobile) {
        UserVo userVo = null;
        try {
            if (feignName.equalsIgnoreCase(SHUSER_NAME)) {
                userVo = userFeignClient.getUserInfoByMobile(loginMobile);
            } else if (feignName.equalsIgnoreCase(ZHXUSER_NAME) && customerSwitchConfigs.getUserQueryByChannelSwitch() == 1) {
                userVo = getUserVoZhx(loginMobile);
            } else {
                userVo = userFeignForCustomerCenterClient.getUserInfoByMobile(loginMobile);
            }
        } catch (Exception ex) {
            log.error("查用户信息出错，手机号{}", loginMobile, ex);
            ObjectCheckUtils.throwCjjException(true, CodeEnum.USER_SYSTEM_ERROR, getUserErrorMessage(ex.getMessage()));
        }
        if (userVo == null) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.USER_NOT_EXIST);
        }
        return userVo;
    }

    /**
     * 中禾信获取用户信息（使用默认渠道查询）
     * @param loginMobile   登录手机号
     * @return  客户信息
     */
    private UserVo getUserVoZhx(String loginMobile) {
        // 当 feignName 为 zhxuser 时，使用 ChannelUserFeignClient 默认使用数禾
        ChannelUserResp channelUserResp = channelUserFeignClient.getUserByMobileAndChannel(loginMobile, ZHX_SHHB_CHANNEL);
        if (channelUserResp != null) {
            // 将 ChannelUserResp 转换为 UserVo
            UserVo userVo = new UserVo();
            userVo.setUid(channelUserResp.getUid());
            userVo.setMobile(channelUserResp.getMobile());
            // ChannelUserResp.getStatus() 返回 String，需要转换为 Meta.Status 枚举
            if (StringUtils.isNotBlank(channelUserResp.getStatus())) {
                try {
                    userVo.setStatus(Meta.Status.valueOf(channelUserResp.getStatus()));
                } catch (IllegalArgumentException e) {
                    log.warn("转换用户状态失败，状态值：{}", channelUserResp.getStatus(), e);
                }
            }
            userVo.setUserAvailable(channelUserResp.getUserAvailable());
            return userVo;
        }
        return null;
    }


    private String getUserErrorMessage(String errorMsg) {
        if (StringUtils.isBlank(errorMsg)) {
            return DEFAULT_ERROR;
        }
        try{
            JSONObject errorInfo = JSON.parseObject(errorMsg);
            return errorInfo.get("message").toString();
        }catch (Exception e){
           return DEFAULT_ERROR;
        }

    }

    /**
     * 获取视图变更日志查询类型
     *
     * @return 视图变更日志查询类型
     */
    public QueryTreeBo getMainInfoEnumType() {
        return customerCenterOperationConfigs.getViewChangeLogType();
    }

    /**
     * 获取客户数据变更日志分页信息
     *
     * @param mainInfoViewChangeLogReq 客户数据变更请求
     * @return 客户数据变更日志分页信息
     */
    public CustomerPageInfo<CustomerChangeLogResp> mainInfoChangeLogs(MainInfoViewChangeLogReq mainInfoViewChangeLogReq) {
        String uid = checkChangeLogReq(mainInfoViewChangeLogReq);
        List<String> queryKeys = buildQueryKeys(mainInfoViewChangeLogReq);
        //获取数据
        List<CustomerChangeLog> customerChangeLogs = customerSnapshotService.getCustomerChangeLogByUid(uid,
                mainInfoViewChangeLogReq.getStartTime(), mainInfoViewChangeLogReq.getEndTime());
        //解析数据
        List<CustomerChangeLogResp> list =
                mainInfoChangeLogs.mainInfoChangeLogs(mainInfoViewChangeLogReq.getCustomerNo(),
                        queryKeys,
                        customerChangeLogs);
        //内存分页
        List<CustomerChangeLogResp> dataList = CollUtil.page(mainInfoViewChangeLogReq.getCurrentPage() - 1,
                mainInfoViewChangeLogReq.getPageSize(),
                list);
        // 数据脱敏处理
        dataList.forEach(item -> {
            item.setCurrentValue(ChangeLogFilterEnum.getMask(item.getCurrentValue(), item.getChangeCode()));
            item.setBeforeValue(ChangeLogFilterEnum.getMask(item.getBeforeValue(), item.getChangeCode()));
        });
        return CustomerPageInfo.build(dataList, list.size());
    }

    /**
     * 根据MainInfoViewChangeLogReq对象构建查询关键字列表。
     * <p>
     * 此方法主要用于处理查询条件中的changeCode参数。根据changeCode的值不同，返回不同的查询关键字列表。
     * 如果changeCode为null，则抛出异常，提示参数为空；如果changeCode为"all"，则返回"all"作为一个查询关键字；
     * 其他情况下，返回changeCode本身的值作为一个查询关键字。
     *
     * @param mainInfoViewChangeLogReq 查询条件对象，包含changeCode等参数。
     * @return 查询关键字列表，通常只包含一个元素。
     */
    private List<String> buildQueryKeys(MainInfoViewChangeLogReq mainInfoViewChangeLogReq) {
        if (StringUtils.isBlank(mainInfoViewChangeLogReq.getChangeCode())) {
            mainInfoViewChangeLogReq.setChangeCode(GlobalConstants.ALL);
        }

        String[] keys = mainInfoViewChangeLogReq.getChangeCode().split(GlobalConstants.COMMA);
        Set<String> queryKeys = new HashSet<>();
        for (String key : keys) {
            if (GlobalConstants.ALL.equalsIgnoreCase(key)) {
                queryKeys.add(GlobalConstants.ALL);
                break;
            }
            QueryTreeBo viewChangeLogType = customerCenterOperationConfigs.getViewChangeLogType();
            JsonPath compile = JsonPath.compile("$.children..[?(@.key=='" + key + "')]");
            List<QueryTreeBo> queryTreeBoList =
                    JSON.parseArray(JSON.toJSONString(compile.read(JSON.toJSONString(viewChangeLogType))),
                            QueryTreeBo.class);
            if (CollectionUtils.isEmpty(queryTreeBoList)) {
                queryKeys.add(key);
            } else if (CollectionUtils.isEmpty(queryTreeBoList.get(0).getChildren())) {
                queryKeys.add(queryTreeBoList.get(0).getKey());
            } else {
                queryKeys.addAll(queryTreeBoList.get(0).getChildren().stream()
                        .map(CustomerViewService::getKeys)
                        .flatMap(Set::stream)
                        .distinct()
                        .collect(Collectors.toList()));
            }
        }
        return new ArrayList<>(queryKeys);
    }


    /**
     * 获取查询树结构中所有节点的键值集合。
     * 该方法通过递归遍历查询树的节点，收集每个节点的键值，并存入集合中。
     * 如果节点没有子节点，则直接添加该节点的键值；如果节点有子节点，则递归处理子节点。
     *
     * @param queryTreeBo 查询树结构的根节点或任意节点，代表待处理的树结构部分。
     * @return 返回一个Set集合，包含所有节点的键值。
     */
    private static Set<String> getKeys(QueryTreeBo queryTreeBo) {
        // 初始化一个HashSet集合，用于存储所有节点的键值。
        Set<String> keys = new HashSet<>();
        // 判断当前节点的子节点列表是否为空，如果为空，则直接将当前节点的键值添加到集合中。
        if (CollectionUtils.isEmpty(queryTreeBo.getChildren())) {
            keys.add(queryTreeBo.getKey());
        } else {
            // 如果当前节点有子节点，则对每个子节点递归调用getKeys方法，将返回的键值集合添加到当前集合中。
            queryTreeBo.getChildren().forEach(item -> {
                keys.addAll(getKeys(item));
            });
        }
        // 返回包含所有节点键值的集合。
        return keys;
    }

    // JSONPath.eval(queryTreeBo,"$.children..[?(@.key=="name")]");

    /**
     * 校验查询变更日志的请求参数。
     * 该方法主要用于在查询主信息变更日志之前，对请求参数进行合法性检查，
     * 包括客户编号的存在性、当前页码和每页大小的设置。
     * 如果客户编号为空，或者根据客户编号查询不到客户信息，则抛出客户不存在的异常。
     * 如果当前页码或每页大小未设置，则默认为第1页和每页10条记录。
     *
     * @param mainInfoViewChangeLogReq 查询主信息变更日志的请求对象，包含客户编号、当前页码和每页大小等信息。
     * @return 返回要查询的用户uid
     */
    private String checkChangeLogReq(MainInfoViewChangeLogReq mainInfoViewChangeLogReq) {
        // 检查客户编号是否为空，如果为空则抛出客户不存在异常
        if (StringUtils.isBlank(mainInfoViewChangeLogReq.getCustomerNo())) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_NOT_EXIST);
        }
        // 如果当前页码未设置，则默认为第1页
        if (mainInfoViewChangeLogReq.getCurrentPage() == null) {
            mainInfoViewChangeLogReq.setCurrentPage(1);
        }
        // 如果每页大小未设置，则默认为10条记录
        if (mainInfoViewChangeLogReq.getPageSize() == null) {
            mainInfoViewChangeLogReq.setPageSize(10);
        }
        // 根据客户编号查询客户信息
        CustomerInfoDto customerInfoDto =
                customerService.findCustomer(CustomerQueryReq.builder()
                        .customerInfoTypeSet(CustomerQueryReq.defaultQueryInfoTypeSet)
                        .customerNo(mainInfoViewChangeLogReq.getCustomerNo())
                        .build());
        // 如果查询不到客户信息，则抛出客户不存在异常
        if (customerInfoDto == null) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_NOT_EXIST);
        }
        return customerInfoDto.getUid();
    }


    /**
     * 日期字符串转换
     *
     * @param dateStr 日期字符串
     * @param toStyle 目标格式
     * @return 转换后的日期字符串
     */
    private static String dateStrConvertDefaultNull(String dateStr, DateStyle toStyle) {
        try {
            Date date = DateUtil.parseDate(dateStr.trim(), DateStyle.YYYYMMDD);
            return DateUtil.dateFormat(date, toStyle);
        } catch (UnsupportedOperationException | IllegalArgumentException ex) {
            log.info("日期字符串格式转换异常,日期字符串:{}，转换格式:{}", dateStr, toStyle.getValue());
        }
        return null;
    }

}
