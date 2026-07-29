package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.base.req.address.CustomerParseAddressInfoReq;
import cn.caijiajia.customercenter.base.resp.address.CustomerParseAddressInfoResp;
import cn.caijiajia.customercenter.base.service.SwitchConfigService;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.base.util.MoreCollectionUtils;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.feignclient.DivisionCodeFeignClient;
import cn.caijiajia.customercenter.customer.po.CustomerAddressParseInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressParseInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerAddressParseService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.DistrictCodeService;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.ICustomerAddressParseType;
import cn.caijiajia.customercenter.customer.service.events.CustomerAddressEventService;
import cn.caijiajia.customeroperation.common.resp.DistrictCodeResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 客户地址操作service
 *
 * @author 黄士民
 * @date 2024/5/13 16:51
 */
@Slf4j
@Service
public class CustomerAddressParseServiceImpl implements ICustomerAddressParseService {

    @Resource
    private CustomerAddressParseInfoRepo customerAddressParseInfoRepo;

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private List<ICustomerAddressParseType> customerAddressParseTypes;

    @Resource
    private CustomerAddressEventService customerAddressEventService;

    @Resource
    private DivisionCodeFeignClient divisionCodeFeignClient;

    @Resource
    private ICustomerMainService customerMainService;

    @Resource
    private SwitchConfigService switchConfigService;

    @Resource
    private DistrictCodeService districtCodeService;
    /**
     * 批量查询用户地址信息
     *
     * @param uid          用户uid
     * @param addressTypes 地址类型 {@link CustomerParseAddressTypeEnum}
     * @param online       true:在线解析, false:从数据查，查不到则在线解析并将结构保存到数据库
     * @return 返回客户的地址相关信息  {@link List}<{@link CustomerParseAddressInfoResp}>
     */
    @Override
    public List<CustomerParseAddressInfoResp> listCustomerAddressInfo(String uid, List<Integer> addressTypes, boolean online) {
        // 检验是否有匹配的地址类型
        List<Integer> notMatchType = addressTypes.stream().filter(addressType -> Objects.isNull(CustomerParseAddressTypeEnum.getByCode(addressType))).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(notMatchType)) {
            // 没有匹配到需要抛错
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_PARSE_ADDRESS_ERR, "listCustomerAddressInfo", notMatchType);
        }

        // 需要解析的地址类型的集合
        final Set<Integer> addressTypeSet = new HashSet<>(addressTypes);
        // 地址解析后的返回值
        final List<CustomerAddressParseInfo> customerAddressParseInfos = new ArrayList<>();


        // 离线从数据库里面查询，不存在的地址再实时解析出来
        Collection<Integer> needAnalysisType = online ? addressTypeSet : filterNotExistAddressType(uid, addressTypeSet, customerAddressParseInfos);

        // 过滤后需要实时解析的地址类型
        final Collection<Integer> realTimeAddressTypeSet = new HashSet<>(needAnalysisType);

        // 过滤无法init的解析类型
        realTimeAddressTypeSet.removeIf(code -> !CustomerParseAddressTypeEnum.getByCode(code).isInitEnabled());

        // 开始处理需要实时解析的地址类型
        handleOnlineAddressType(uid, realTimeAddressTypeSet, customerAddressParseInfos);

        return buildParseAddressInfoResult(customerAddressParseInfos);
    }

    /**
     * 处理需要实时解析的地址类型
     *
     * @param uid                       客户uid
     * @param realTimeAddressTypeSet    需要解析的地址类型结合
     * @param customerAddressParseInfos 客户解析后信息汇总
     */
    private void handleOnlineAddressType(String uid, Collection<Integer> realTimeAddressTypeSet, List<CustomerAddressParseInfo> customerAddressParseInfos) {
        CustomerMainInfo customerMainInfo = customerMainInfoRepo.findOneByUid(uid);
        // 如果需要实时解析的地址为空不处理
        if (!realTimeAddressTypeSet.isEmpty()) {
            // 开始解析地址
            realTimeAddressTypeSet.forEach(type -> {
                try {
                    // 根据uid + type解析地址
                    CustomerAddressParseInfoBo customerAddressParseInfoBo = parseAddressInfoByUid(type, uid);

                    if (Objects.nonNull(customerAddressParseInfoBo)) {
                        customerAddressParseInfoBo.setUid(uid);
                        // 如果客户存在，则设置客户ID
                        Optional.ofNullable(customerMainInfo).ifPresent(info -> customerAddressParseInfoBo.setCustomerNo(info.getCustomerNo()));
                        CustomerAddressParseInfo customerAddressParseInfo = new CustomerAddressParseInfo();
                        BeanUtils.copyProperties(customerAddressParseInfoBo, customerAddressParseInfo);

                        customerAddressParseInfos.add(customerAddressParseInfo);

                        // 异步保存解析结果
                        pushParseEventListener(customerAddressParseInfoBo);

                    }
                } catch (Exception e) {
                    LogUtil.warn("地址解析异常", "CustomerAddressParseServiceImpl", e, uid);
                }
            });

        }
    }

    /**
     * 判断解析成功后，异步更新记录到地址解析表
     *
     * @param customerAddressParseInfoBo 解析结果
     */
    private void pushParseEventListener(CustomerAddressParseInfoBo customerAddressParseInfoBo) {
        // 判断地址解析是否成功
        if (customerAddressParseInfoBo.isParseSuccess()) {
            // 通过spring事件的方式去更新地址信息
            customerAddressEventService.pushCustomerAddressParseEventListener(customerAddressParseInfoBo);
        }
    }

    /**
     * 构建地址解析的返回结果
     *
     * @param customerAddressParseInfos 当前需要返回的所有地址信息
     * @return 返回结果
     */
    private List<CustomerParseAddressInfoResp> buildParseAddressInfoResult(List<CustomerAddressParseInfo> customerAddressParseInfos) {
        List<CustomerParseAddressInfoResp> userAddressInfoResps = new ArrayList<>();
        customerAddressParseInfos.forEach(userAddressParseInfo -> {
            // 转换结果
            CustomerParseAddressInfoResp resp = covertParseInfo(userAddressParseInfo);
            userAddressInfoResps.add(resp);
        });
        return userAddressInfoResps;
    }

    /**
     * 将解析后的结果转换成resp返回
     *
     * @param userAddressParseInfo 转换后的地址结果
     * @return 返回resp数据
     */
    private CustomerParseAddressInfoResp covertParseInfo(CustomerAddressParseInfo userAddressParseInfo) {
        CustomerParseAddressInfoResp resp = new CustomerParseAddressInfoResp();
        BeanUtils.copyProperties(userAddressParseInfo, resp);
        resp.setParseType(CustomerParseAddressTypeEnum.getByCode(userAddressParseInfo.getParseType()));
        resp.setSuccess(Objects.nonNull(userAddressParseInfo.getProvinceCode())
                && Objects.nonNull(userAddressParseInfo.getProvinceName()));
        optimizeParseValue(resp);
        resp.setAddress(userAddressParseInfo.getDetailAddress());
        return resp;
    }

    /**
     * 离线数据，优先从数据库里面查询，最后将数据库中没有的type返回，走实时解析流程
     *
     * @param uid                       客户uid
     * @param addressTypeSet            需要解析的地址类型
     * @param customerAddressParseInfos 解析结果的List
     * @return 需要实时解析的类型
     */
    private Collection<Integer> filterNotExistAddressType(String uid, Set<Integer> addressTypeSet, List<CustomerAddressParseInfo> customerAddressParseInfos) {
        // 使用离线数据的原因是因为实时计算相对会耗时一点，为了性能考虑增加了实时，后续看可否都走实时的计算即可
        List<CustomerAddressParseInfo> listUserAddressInfo = customerAddressParseInfoRepo.listUserAddressInfo(uid, addressTypeSet);
        customerAddressParseInfos.addAll(listUserAddressInfo);
        // 数据库中已经存在的地址类型
        Set<Integer> hasAddressTypeSet = customerAddressParseInfos.stream().map(CustomerAddressParseInfo::getParseType).collect(Collectors.toSet());
        // 计算差值
        return CollectionUtils.subtract(addressTypeSet, hasAddressTypeSet);
    }

    /**
     * 进行解析后的地址信息优化
     *
     * @param resp 需要返回的数据
     */
    private void optimizeParseValue(CustomerParseAddressInfoResp resp) {
        CustomerParseAddressTypeEnum parseType = resp.getParseType();
        String parseValue = resp.getParseValue();
        if (!StringUtils.hasText(parseValue) || Objects.isNull(parseType)) {
            return;
        }

        switch (parseType) {
            case ID_CARD_NO:
                resp.setIdCardNo(parseValue);
                break;
            case ID_CARD_ADDRESS:
                resp.setIdCardAddress(parseValue);
                break;
            case LBS_ADDRESS:
                resp.setLbsAddress(parseValue);
                break;
            case MOBILE:
                resp.setMobile(parseValue);
                break;
            case LOCATION_ADDRESS:
                resp.setUserCheckAddress(parseValue);
                break;
            case IP_ADDRESS:
                resp.setIp(parseValue);
                break;
            case NETWORK_PROXY_ADDRESS:
                resp.setNetworkProxyAddress(parseValue);
                break;
            case COMPANY_NAME:
                resp.setCompanyName(parseValue);
                break;
            default:
                break;
        }
    }

    /**
     * 根据uid解析地址信息
     *
     * @param parseTypeCode 解析类型code
     * @param uid           客户uid
     * @return 返回解析后的地址信息
     */
    private CustomerAddressParseInfoBo parseAddressInfoByUid(Integer parseTypeCode, String uid) {
        // 根据策略路由
        CustomerParseAddressTypeEnum parseType = CustomerParseAddressTypeEnum.getByCode(parseTypeCode);
        if(!parseType.isInitEnabled()){
            return null;
        }
        return customerAddressParseTypes.stream().filter(p -> p.isSupported(parseType)).findFirst()
                .map(addressParseType -> addressParseType.parseByUid(uid)).orElse(null);
    }

    /**
     * 根据uid + 地址类型 + 实时/离线查询客户地址信息
     *
     * @param uid         客户uid
     * @param addressType 地址类型
     * @param online      实时/离线
     * @return 返回数据
     */
    @Override
    public CustomerParseAddressInfoResp queryCustomerAddressInfo(String uid, Integer addressType, boolean online) {
        List<Integer> addressTypes = Lists.newArrayList(addressType);
        List<CustomerParseAddressInfoResp> parseAddressInfoList = listCustomerAddressInfo(uid, addressTypes, online);
        // 获取第一个返回结果
        return MoreCollectionUtils.getFirst(parseAddressInfoList);
    }

    /**
     * 解析用户地址信息
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    @Override
    public CustomerParseAddressInfoResp parseAddressInfo(CustomerParseAddressInfoReq req) {
        CustomerAddressParseInfoBo customerAddressParseInfoBo = parseAddressInfoByValue(req);
        CustomerAddressParseInfo customerAddressParseInfo = new CustomerAddressParseInfo();
        BeanUtils.copyProperties(customerAddressParseInfoBo, customerAddressParseInfo);

        return covertParseInfo(customerAddressParseInfo);
    }

    private CustomerAddressParseInfoBo parseAddressInfoByValue(CustomerParseAddressInfoReq req) {
        CustomerParseAddressTypeEnum parseType = CustomerParseAddressTypeEnum.getByCode(req.getParseType());
        if (parseType == null) {
            throw new CjjClientException(422, "不支持解析");
        }

        return customerAddressParseTypes.stream()
                .filter(p -> p.isSupported(parseType))
                .findFirst()
                .map(addressParseType -> addressParseType.parse(req.getParseValue()))
                .orElseThrow(() -> new CjjClientException(422, "不支持的解析类型：" + parseType));

    }

    /**
     * 批量解析用户地址信息
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    @Override
    public List<CustomerParseAddressInfoResp> batchParseAddressInfo(List<CustomerParseAddressInfoReq> req) {
        List<CustomerParseAddressInfoResp> resps = new ArrayList<>();
        for (CustomerParseAddressInfoReq parseAddressInfoReq : req) {
            CustomerParseAddressInfoResp parseAddressInfoResp = parseAddressInfo(parseAddressInfoReq);
            resps.add(parseAddressInfoResp);
        }
        return resps;
    }

    /**
     * 接受地址解析变更事件，进行地址的保存和修改
     *
     * @param customerAddressParseInfoBo 地址解析bo
     */
    @Override
    public void saveOrUpdateUserAddressParseInfo(CustomerAddressParseInfoBo customerAddressParseInfoBo) {
        String uid = customerAddressParseInfoBo.getUid();
        CustomerParseAddressTypeEnum parseType = CustomerParseAddressTypeEnum.getByCode(customerAddressParseInfoBo.getParseType());

        CustomerAddressParseInfo customerAddressParseInfo = customerAddressParseInfoRepo.queryUserAddressInfo(uid, parseType.getCode());

        if (customerAddressParseInfo != null) {
            // 需要判断数据是否发生过变更
            if (!isSameContentUserAddressParseInfo(customerAddressParseInfoBo, customerAddressParseInfo)) {
                saveNewCustomerAddressParseInfo(customerAddressParseInfoBo);
            }
            return;
        }

        // 数据不存在，优先先删除相关的记录，再执行插入
        customerAddressParseInfoRepo.deleteAddressParseInfo(uid, parseType.getCode());
        saveNewCustomerAddressParseInfo(customerAddressParseInfoBo);

    }

    /**
     * 获取身份证地址所在城市
     *
     * @param uid 用户uid
     */
    @Override
    public String getIdCardAddressCity(String uid) {
        //获取客户主要信息
        CustomerMainInfo customer = customerMainService.findCustomerByUid(uid);
        if (customer == null) return null;
        if (!StringUtils.hasText(customer.getIdentificationAddress())) {
            return null;
        }
        String identAddress = customer.getIdentificationAddress();
        try {
            //直接调用本地服务
            DistrictCodeResp districtCodeResp =
                    districtCodeService.getIdAddressDivisionCode(cn.caijiajia.customeroperation.common.req.IdAddressReq.builder().idAddress(identAddress).build());
            if (null != districtCodeResp) {
                return districtCodeResp.getCity();
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    /**
     * 执行保存地址解析的结果到数据库
     *
     * @param customerAddressParseInfoBo
     */
    private void saveNewCustomerAddressParseInfo(CustomerAddressParseInfoBo customerAddressParseInfoBo) {
        CustomerAddressParseInfo newAddressParseInfo = new CustomerAddressParseInfo();
        BeanUtils.copyProperties(customerAddressParseInfoBo, newAddressParseInfo);
        newAddressParseInfo.setParseType(customerAddressParseInfoBo.getParseType());
        customerAddressParseInfoRepo.save(newAddressParseInfo);
    }

    /**
     * 判断数据是否有发生过变更
     *
     * @param originData 原始值 本次地址解析的bo
     * @param dbData     期望值 数据库的数据
     * @return 是否变更
     */
    private boolean isSameContentUserAddressParseInfo(CustomerAddressParseInfoBo originData,
                                                      CustomerAddressParseInfo dbData) {
        CustomerAddressParseInfoBo dbParseInfoBo = new CustomerAddressParseInfoBo();
        BeanUtils.copyProperties(dbData, dbParseInfoBo);
        return originData.equals(dbParseInfoBo);
    }
}
