package cn.caijiajia.customercenter.customer.verify;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.util.AnnotationValidateUtils;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.customercenter.customer.verify.items.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * 客户校验服务
 * 负责校验客户数据的操作是否合法，并且对部分字段进行赋值修改
 *
 * @author 付晓飞
 * @date 2024/4/25 11:06 上午
 */
@Component
public class CustomerVerify {

    @Resource
    private UserExistVerifyItem userExistVerifyItem;

    @Resource
    private SourceApplicationVerifyItem sourceApplicationVerifyItem;

    @Resource
    private CustomerTemplateVerifyItem customerTemplateVerifyItem;

    @Resource
    private CertificateNoVerifyItem certificateNoVerifyItem;

    @Resource
    private CertificateNoExistVerifyItem certificateNoExistVerifyItem;

    @Resource
    private CustomerRealnamedVerifyItem customerRealnamedVerifyItem;

    @Resource
    private CustomerConfigs customerConfigs;

    @Resource
    private CommonConfigs commonConfigs;

    /**
     * 创建非实名客户场景下的业务校验
     * {@link ICustomerService#preCreate(CustomerPreCreateReq)}
     *
     * @param req 用户操作请求
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerPreCreateVerify(CustomerPreCreateReq req) {
        if (req == null) {
            ExceptionUtil.throwException(CodeEnum.CREATE_CUSTOMER_VERIFY_ERR.getCode(), "原始数据不能为空");
        }
        // 校验用户是否存在
        userExistVerifyItem.verify(req.getUid(), req.getChannel());
        // 校验请求应用是否可以操作该业务场景
        sourceApplicationVerifyItem.verify(req.getScene());
        // 校验证件号码是否被其他用户实名 暂不校验
        certificateNoExistVerifyItem.verify(req.getCertificateType(), req.getCertificateNo(), req.getUid());
        // 校验证件号码是否有效
        certificateNoVerifyItem.verify(req.getCertificateType(), req.getCertificateNo(), null, null);
    }

    /**
     * 创建客户场景下的业务校验
     * {@link ICustomerService#create(CustomerCreateReq)}
     *
     * @param req      用户操作请求
     * @param customer 客户主要信息
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerCreateVerify(CustomerCreateReq req, CustomerMainInfo customer) {
        if (req == null) {
            ExceptionUtil.throwException(CodeEnum.CREATE_CUSTOMER_VERIFY_ERR.getCode(), "原始数据不能为空");
        }
        // 校验用户收入上下限
        verifyIncomeLimit(req);
        // 校验用户是否存在
        userExistVerifyItem.verify(req.getUid(), req.getChannel());
        // 校验用户是否已经实名且身份证件号码是否一致
        customerRealnamedVerifyItem.verify(req, customer);
        // 校验请求应用是否可以操作该业务场景
        sourceApplicationVerifyItem.verify(req.getScene());
        // 校验证件号码是否被其他用户实名，已通过实名的用户不校验
        if (customer == null || customer.certificateNoCanChange()) {
            certificateNoExistVerifyItem.verify(req.getCertificateType(), req.getCertificateNo(), req.getUid());
        }
        // 校验证件号码是否有效
        String certificateValidTo = req.getCertificateValidTo();
        certificateNoVerifyItem.verify(req.getCertificateType(), req.getCertificateNo(), req.getCertificateValidFrom(), certificateValidTo);
        // 校验客户模板
        customerTemplateVerifyItem.verify(req);
        // 校验联系人列表中联系人关系是否非本人
        if (!CollectionUtils.isEmpty(req.getContactList())) {
            req.getContactList().forEach(x -> {
                if (commonConfigs.getIsCqxdOrZhx() != 1) {
                    // 手机号不一致并且关系非本人才通过，否则校验不通过
                    if (x.getContactRelation() == ContactRelationEnum.USER_RELATION_SELF) {
                        ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_CONTACT_RELATION_ERR, "customerCreate", req.getUid());
                    }
                    if (StringUtils.equals(x.getContactMobile(), req.getMobile())) {
                        ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_CONTACT_MOBILE_ERR, "customerContactCreate", req.getUid());
                    }
                }
                AnnotationValidateUtils.validate(x);
            });
        }
        // 民族校验 暂时不开
//        if (StringUtils.isNotBlank(req.getNation())) {
//            NationEnum nationEnum = NationEnum.getByName(req.getNation());
//            if (nationEnum == null) {
//                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_NATION_ERROR, "customerCreate", req.getUid());
//            }
//        }
    }

    /**
     * 实名认证信息校验
     * {@link ICustomerService#realName(CustomerRealNameReq)}
     *
     * @param realNameReq      实名认证信息
     * @param customerMainInfo 客户信息
     * @throws CjjClientException 校验异常时抛出
     */
    public void realNameVerify(CustomerRealNameReq realNameReq, CustomerMainInfo customerMainInfo) {
        // 1. 客户信息状态校验（是否为终态：已实名）
        if (customerMainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "realNameVerify", realNameReq.getUid());
        }
        if (customerMainInfo.getRealname() == realNameReq.getRealnameStatus().getCode()) {
            return;
        }
        if (StringUtils.equals(customerMainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, "realNameVerify", realNameReq.getUid());
        }
        // 2. 状态流转校验
        if (realNameReq.getRealnameStatus() != CustomerRealnameStatus.REALNAME
                && realNameReq.getRealnameStatus() != CustomerRealnameStatus.REALNAME_REJECTED) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CRVE_CUSTOMER_REALNAME_REQ_STATUS_ERROR, "realNameVerify", realNameReq.getUid());
        }
        if (customerMainInfo.getRealname() == CustomerRealnameStatus.REALNAME.getCode()
                && customerMainInfo.getRealname() != realNameReq.getRealnameStatus().getCode()) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CRVE_CUSTOMER_REALNAMEED, "realNameVerify", realNameReq.getUid());
        }
        if (customerMainInfo.getRealname() != CustomerRealnameStatus.TO_REALNAME.getCode()
                && customerMainInfo.getRealname() != realNameReq.getRealnameStatus().getCode()) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CRVE_CUSTOMER_REALNAME_STATUS_ERROR, "realNameVerify", realNameReq.getUid());
        }
        // 3. 状态下数据完整性校验（实名时证件号不能为空）
        if (realNameReq.getRealnameStatus() == CustomerRealnameStatus.REALNAME && StringUtils.isBlank(customerMainInfo.getCertificateNo())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CRVE_CUSTOMER_CERTIFICATE_EMPTY, "realNameVerify", realNameReq.getUid());
        }
        // 4. 实名时实名时间是否不存在
        if (realNameReq.getRealnameStatus() == CustomerRealnameStatus.REALNAME && realNameReq.getRealnameTime() == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CRVE_CUSTOMER_REALNAME_TIME_EXIST, "realNameVerify", realNameReq.getUid());
        }
        if (realNameReq.getRealnameStatus() == CustomerRealnameStatus.REALNAME_REJECTED) {
            realNameReq.setRealnameTime(null);
        }
    }

    /**
     * 客户查询场景下的业务校验
     * 校验内容：查询数据类型是否为空；传参是否正常
     * {@link ICustomerService#findCustomer(CustomerQueryReq)}
     *
     * @param queryReq         客户查询请求
     * @param customerMainInfo 客户主要信息
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerQueryVerify(CustomerQueryReq queryReq, CustomerMainInfo customerMainInfo) {
        // 1. 校验查询数据类型是否为空
        Set<CustomerInfoType> typeSet = queryReq.getCustomerInfoTypeSet();
        if (CollectionUtils.isEmpty(typeSet)) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_INFO_TYPE_EMPTY, "customerQuery", queryReq);
        }
        // 2. 校验传参是否为空：uid、customerNo、（certificateNo、certificateType）其中之一必填
        String customerNo = queryReq.getCustomerNo();
        String uid = queryReq.getUid();
        String certificateNo = queryReq.getCertificateNo();
        CertificateType certificateType = queryReq.getCertificateType();
        boolean certificateNoIsNull = StringUtils.isBlank(certificateNo) || certificateType == null;
        if (StringUtils.isBlank(customerNo) && StringUtils.isBlank(uid) && certificateNoIsNull) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_UID_OR_CUSTOMER_EMPTY, "customerQuery", queryReq);
        }
        if (customerMainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "customerQuery", queryReq);
        }
        // 查询渠道相关信息时，渠道必传
//        if (!typeSet.contains(CustomerInfoType.MAIN_INFO) || typeSet.size() > 1) {
//            if (StringUtils.isBlank(queryReq.getChannel())) {
//                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_CHANNEL_EMPTY, "customerQuery", queryReq);
//            }
//        }
    }


    /**
     * 客户查询场景下的业务校验
     * 校验内容：查询数据类型是否为空；传参是否正常
     * {@link ICustomerService#findCustomerBatch(CustomerBatchQueryReq)}
     *
     * @param batchQueryReq 客户查询请求
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerQueryVerify(CustomerBatchQueryReq batchQueryReq) {
        // 1. 校验查询数据类型是否为空
        Set<CustomerInfoType> typeSet = batchQueryReq.getCustomerInfoTypeSet();
        if (CollectionUtils.isEmpty(typeSet)) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_INFO_TYPE_EMPTY, "customerBatchQuery", batchQueryReq);
        }
        // 2. 校验传参是否为空：uid、customerNo、（certificateNo、certificateType）、mobile 其中之一必填
        List<String> uids = batchQueryReq.getUids();
        List<String> mobiles = batchQueryReq.getMobiles();
        List<String> customerNos = batchQueryReq.getCustomerNos();
        List<String> certificateNos = batchQueryReq.getCertificateNos();
        if (CollectionUtils.isEmpty(customerNos) && CollectionUtils.isEmpty(uids)
                && CollectionUtils.isEmpty(certificateNos) && CollectionUtils.isEmpty(mobiles)) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_QUERY_PARAMS_MISSING_ERR, "customerBatchQuery", batchQueryReq);
        }
        // 3. 校验查询数据数量
        // uid不能超过1000条
        if (CollectionUtils.isNotEmpty(uids) && uids.size() >= 1000) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_QUERY_DATA_LARGE, "customerBatchQuery", batchQueryReq);
        }
        // 手机号不能超过1000条
        if (CollectionUtils.isNotEmpty(mobiles) && mobiles.size() >= 1000) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_QUERY_DATA_LARGE, "customerBatchQuery", batchQueryReq);
        }
        // 客户号不能超过1000条
        if (CollectionUtils.isNotEmpty(customerNos) && customerNos.size() >= 1000) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_QUERY_DATA_LARGE, "customerBatchQuery", batchQueryReq);
        }
        // 证件号不能超过1000条
        if (CollectionUtils.isNotEmpty(certificateNos) && certificateNos.size() >= 1000) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_QUERY_DATA_LARGE, "customerBatchQuery", batchQueryReq);
        }
    }

    /**
     * 客户证件信息更新校验
     * 校验内容：检查客户证件号和现有数据是否一致；
     * {@link ICustomerService#updateCustomerCertificate(CustomerCertificateUpdateReq)}
     *
     * @param req 客户证件信息
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerCertificateUpdateVerify(CustomerCertificateUpdateReq req, CustomerMainInfo mainInfo) {
        // 校验客户是否存在
        if (mainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "customerCertificateUpdateVerify", req);
        }
        // 客户状态是否为注销
        if (StringUtils.equals(mainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, "customerStatusUpdate", req.getUid());
        }
        // 校验证件号码是否一致
        if (!mainInfo.certificateNoCanChange() && StringUtils.isNotBlank(req.getCertificateNo())
                && !StringUtils.equalsIgnoreCase(req.getCertificateNo(), mainInfo.getCertificateNo())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_CERTIFICATE_NO_DIFF_ERROR, "customerCertificateUpdateVerify", req);
        }
        // 校验用户uid是否一致
        if (!StringUtils.equals(req.getUid(), mainInfo.getUid())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.USER_CUSTOMER_NO_UID_MATCH_ERROR, "customerCertificateUpdateVerify", req);
        }
        // 校验证件图片是否变更
//        certificateImgVerify(req.getName(), req.getGender(), req.getCertificateType(), req.getCertificateFrontId(), req.getCertificateBackId(), mainInfo);
        // 校验请求应用是否可以操作该业务场景
        sourceApplicationVerifyItem.verify(req.getScene());
        // 校验证件是否有效
        certificateNoVerifyItem.weakVerify(req.getCertificateType(), req.getCertificateNo(), req.getCertificateValidFrom(), req.getCertificateValidTo());
        // 民族校验 暂时不开
//        if (StringUtils.isNotBlank(req.getNation())) {
//            NationEnum nationEnum = NationEnum.getByName(req.getNation());
//            if (nationEnum == null) {
//                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_NATION_ERROR, "customerCertificateUpdateVerify", req.getUid());
//            }
//        }
    }

    /**
     * 客户状态更新校验
     * 校验内容：检查客户是否存在；客户状态是否为注销
     * {@link ICustomerService#close(CustomerStatusReq)}
     * {@link ICustomerService#block(CustomerStatusReq)}
     * {@link ICustomerService#unblock(CustomerStatusReq)}
     *
     * @param statusReq 客户状态信息
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerStatusUpdateVerify(CustomerStatusReq statusReq, CustomerMainInfo mainInfo) {
        // 检查客户是否存在
        if (mainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "customerStatusUpdate", statusReq.getUid());
        }
        // 客户状态是否为注销
        if (StringUtils.equals(mainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, "customerStatusUpdate", statusReq.getUid());
        }
    }

    /**
     * 客户修改校验
     *
     * @param req         客户修改请求
     * @param srcMainInfo 原客户主要信息
     */
    public void customerUpdateVerify(CustomerUpdateReq req, CustomerMainInfo srcMainInfo) {
        if (srcMainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "customerUpdateVerify", req.getUid());
        }
        if (StringUtils.equals(srcMainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, "customerUpdateVerify", req.getUid());
        }
        if (!StringUtils.equals(req.getUid(), srcMainInfo.getUid())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.USER_CUSTOMER_NO_UID_MATCH_ERROR, "customerUpdateVerify", req.getUid());
        }
        verifyIncomeLimit(req);
    }

    /**
     * 客户学历信息校验
     *
     * @param req         客户学历信息请求
     * @param srcMainInfo 原客户主要信息
     */
    public void customerEducationInfoVerify(CustomerEducationReq req, CustomerMainInfo srcMainInfo) {
        // 校验客户是否存在
        if (srcMainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "customerInfoSupplementVerify", req);
        }
        // 客户状态是否为注销
        if (StringUtils.equals(srcMainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, "customerInfoSupplementVerify", req.getUid());
        }
        if (!StringUtils.equals(req.getUid(), srcMainInfo.getUid())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.USER_CUSTOMER_NO_UID_MATCH_ERROR, "customerUpdateVerify", req.getUid());
        }
    }

    /**
     * 客户删除校验
     *
     * @param srcMainInfo 客户信息
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerDeleteVerify(CustomerMainInfo srcMainInfo, BaseReq req) {
        // 校验客户是否存在
        if (srcMainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "customerDeleteVerify", req);
        }
        // 校验用户是否在安全列表中
        if (!customerConfigs.getSafeIdList().contains(srcMainInfo.getLatestMobile())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.ERR_UID_NOT_EXISTS, "customerDeleteVerify", req);
        }
    }

    /**
     * 校验收入上下限是否正确
     * 只传上下限其一的话，会被赋值为一致
     *
     * @param req 客户创建请求
     */
    private void verifyIncomeLimit(CustomerCreateReq req) {
        // 校验收入上下限是否正确
        Integer incomeLowerLimit = req.getIncomeLowerLimit();
        boolean lowerLimitNull = incomeLowerLimit == null;
        Integer incomeUpperLimit = req.getIncomeUpperLimit();
        boolean upperLimitNull = incomeUpperLimit == null;
        if (!lowerLimitNull && !upperLimitNull) {
            if (incomeLowerLimit < 0 || incomeUpperLimit < 0) {
                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_CUSTOMER_INCOME_VERIFY_ERROR, "customerCreate", incomeLowerLimit, incomeUpperLimit);
            }
            if (incomeLowerLimit > incomeUpperLimit) {
                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_CUSTOMER_INCOME_VERIFY_ERROR, "customerCreate", incomeLowerLimit, incomeUpperLimit);
            }
        }
    }

    /**
     * 校验收入上下限是否正确
     * 只传上下限其一的话，会被赋值为一致
     *
     * @param req 客户创建请求
     */
    private void verifyIncomeLimit(CustomerUpdateReq req) {
        // 校验收入上下限是否正确
        Integer incomeLowerLimit = req.getIncomeLowerLimit();
        boolean lowerLimitNull = incomeLowerLimit == null;
        Integer incomeUpperLimit = req.getIncomeUpperLimit();
        boolean upperLimitNull = incomeUpperLimit == null;
        if (!lowerLimitNull && !upperLimitNull) {
            if (incomeLowerLimit < 0 || incomeUpperLimit < 0) {
                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_CUSTOMER_INCOME_VERIFY_ERROR, "customerUpdate", incomeLowerLimit, incomeUpperLimit);
            }
            if (incomeLowerLimit > incomeUpperLimit) {
                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_CUSTOMER_INCOME_VERIFY_ERROR, "customerUpdate", incomeLowerLimit, incomeUpperLimit);
            }
        }
    }

    /**
     * 客户证件信息更新校验
     * 校验内容：检查客户证件号和现有数据是否一致；
     *
     * @param name               姓名
     * @param gender             性别
     * @param certificateType    证件类型
     * @param certificateFrontId 身份证正面
     * @param certificateBackId  身份证反面
     * @param sourceMainInfo     原数据
     * @throws CjjClientException 校验异常时抛出
     */
    private void certificateImgVerify(String name, String gender, CertificateType certificateType, String certificateFrontId,
                                      String certificateBackId, CustomerMainInfo sourceMainInfo) {
        // 校验身份证上的信息是否发生变更，但身份证影像件无变更
        boolean noChangeFlag = StringUtils.equals(certificateFrontId, sourceMainInfo.getCertificateFrontId()) && (certificateType == CertificateType.ID_CARD);
        // 传参身份证正面无变更且是身份证，且库里数据也为身份证时，进行校验
        if (noChangeFlag && StringUtils.equals(sourceMainInfo.getCertificateType(), CertificateType.ID_CARD.getDesc())) {
            if (!StringUtils.equals(certificateBackId, sourceMainInfo.getCertificateBackId())) {
                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_ID_CARD_IMG_NO_CHANGE_ERROR, "customerCertificateUpdateVerify", certificateBackId);
            }
            if (!StringUtils.equals(name, sourceMainInfo.getName())) {
                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_ID_CARD_IMG_NO_CHANGE_ERROR, "customerCertificateUpdateVerify", name);
            }
            if (!StringUtils.equals(gender, sourceMainInfo.getGender())) {
                ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_ID_CARD_IMG_NO_CHANGE_ERROR, "customerCertificateUpdateVerify", gender);
            }
        } else if (noChangeFlag) {
            // 传参身份证正面无变更且数据库非身份证证件类型，则抛出异常
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CCVE_ID_CARD_IMG_NO_CHANGE_ERROR, "customerCertificateUpdateVerify", certificateType);
        }
    }
}