package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.base.util.AnnotationValidateUtils;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.base.util.ValidatorUtil;
import cn.caijiajia.customercenter.customer.bo.CustomerInfoBaseBo;
import cn.caijiajia.customercenter.customer.bo.CustomerInfoBo;
import cn.caijiajia.customercenter.customer.po.CustomerHash;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerHashRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerHashService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.base.MoreObjects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 客户信息hash处理类
 *
 * @author 黄士民
 * @date 2024/5/10 16:58
 */
@Slf4j
@Service
public class CustomerHashServiceImpl implements ICustomerHashService {

    @Resource
    private CustomerHashRepo customerHashRepo;

    @Resource
    private ICustomerMainService customerMainService;

    @Resource
    private DistributedLock distributedLock;

    private static final String CUSTOMER_HASH_LOCK_KEY = "customerHash:%s:%s";

    /**
     * 保存或者更新用户的hash信息
     *
     * @param customerInfoBaseBo 入参bo
     */
    @Override
    public void saveOrUpdateCustomerHash(CustomerInfoBaseBo customerInfoBaseBo) {
        // 优先进行参数非空，校验
        AnnotationValidateUtils.validate(customerInfoBaseBo);

        // 手机号、身份证为空，不用走后续更新逻辑
        if (StringUtils.isAnyBlank(customerInfoBaseBo.getMobile(), customerInfoBaseBo.getCertificateNo())) {
            return;
        }

        String lockKey = String.format(CUSTOMER_HASH_LOCK_KEY, customerInfoBaseBo.getUid(), customerInfoBaseBo.getCertificateNo());
        try {
            distributedLock.lock(lockKey);
            // 开始处理客户的hash数据
            handlerCustomerHash(customerInfoBaseBo);

        } catch (Exception e) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.ERR_SAVE_CUSTOMER_HASH, "CustomerHashServiceImpl", customerInfoBaseBo);
        } finally {
            distributedLock.unlock(lockKey);

        }


    }

    /**
     * 开始处理客户的hash信息
     *
     * @param customerInfoBaseBo 保存了客户当前数据的bo，例：uid + 手机号 + 身份证 + 姓名
     */
    private void handlerCustomerHash(CustomerInfoBaseBo customerInfoBaseBo) {
        // 当姓名为空时，兜底需要从mainInfo中获取数据
        if (StringUtils.isBlank(customerInfoBaseBo.getName())) {
            buildNameFromDb(customerInfoBaseBo);
        }

        // 根据uid查询用户hash
        CustomerHash customerHash = customerHashRepo.findHashByUid(customerInfoBaseBo.getUid());

        // 针对用户hash的处理bo
        CustomerInfoBo customerHashBo = new CustomerInfoBo();
        customerHashBo.setUid(customerInfoBaseBo.getUid());
        customerHashBo.setCertificateNo(customerInfoBaseBo.getCertificateNo());
        customerHashBo.setMobile(customerInfoBaseBo.getMobile());
        customerHashBo.setName(customerInfoBaseBo.getName());

        if (customerHash == null) {
            // 为空，新增数据
            saveCustomerHash(customerHashBo);
        } else {
            //不为空，判断是否需要更新数据（更新手机号/身份证号/还是手机号和身份证号都更新）
            updateCustomerHash(customerHash, customerHashBo);
        }
    }

    /**
     * 如果上游传的身份证、姓名、手机号有一个为空时，从数据库获取数据
     *
     * @param customerInfoBaseBo 保存了客户当前数据的bo，例：uid + 手机号 + 身份证 + 姓名
     */
    private void buildNameFromDb(CustomerInfoBaseBo customerInfoBaseBo) {
        CustomerMainInfo infoRepoOneByUid = customerMainService.findCustomerByUid(customerInfoBaseBo.getUid());
        if (infoRepoOneByUid != null) {
            String name = MoreObjects.firstNonNull(customerInfoBaseBo.getName(), infoRepoOneByUid.getName());
            customerInfoBaseBo.setName(name);
        }
    }

    /**
     * 更新库中的hash记录
     *
     * @param customerHashBo 需要操作客户hash的bo
     * @param currentHash    当前数据库的数据
     */
    private void updateCustomerHash(CustomerHash currentHash, CustomerInfoBo customerHashBo) {

        // check手机号、身份证、姓名和数据库中的是否一致
        if (checkNeedUpdateHashDb(currentHash, customerHashBo)) {

            CustomerHash updateCustomerHash = new CustomerHash();
            // 使用id更新数据
            updateCustomerHash.setId(currentHash.getId());
            BeanUtils.copyProperties(customerHashBo, updateCustomerHash);

            // 更新数据
            customerHashRepo.updateByPrimaryKey(updateCustomerHash);
        }


    }

    /**
     * 校验手机号、身份证、姓名和数据库里的是否一致,<br>
     * 不一致的话，拿当前的更新数据库的数据，并且更新hash
     *
     * @param currentHash    数据库查询返回的数据
     * @param customerHashBo hash的bo
     */
    private boolean checkNeedUpdateHashDb(CustomerHash currentHash, CustomerInfoBo customerHashBo) {
        String certificateNo = customerHashBo.getCertificateNo();
        String mobile = customerHashBo.getMobile();
        String name = customerHashBo.getName();
        boolean[] needCheckHash = {false};

        // 数据库的和当前的身份证不一致，更新身份证相关数据（数据库数据可能为空，也是true）
        ValidatorUtil.checkMatchOrUpdate(certificateNo, currentHash.getCertificateNo(),
                idNo -> {
                    log.info("用户身份证号码变更uid:{},变更前:{},变更后:{},需更新撞库表身份证号码,", currentHash.getUid(), currentHash.getCertificateNo(), idNo);
                    customerHashBo.buildCertificateNoRelatedData();
                    needCheckHash[0] = true;
                });

        // 数据库的和当前的手机号不一致，更新手机号相关数据（数据库数据可能为空，也是true）
        ValidatorUtil.checkMatchOrUpdate(mobile, currentHash.getMobile(),
                m -> {
                    log.info("用户手机号变更uid:{},变更前:{},变更后:{},需更新撞库表手机号", currentHash.getUid(), currentHash.getMobile(), mobile);
                    customerHashBo.buildMobileRelatedData();
                    needCheckHash[0] = true;
                });

        // 数据库的和当前的姓名不一致，更新姓名相关数据（数据库数据可能为空，也是true）
        ValidatorUtil.checkMatchOrUpdate(name, currentHash.getName(),
                n -> {
                    log.info("用户姓名变更uid:{},变更前:{},变更后:{},需更新撞库表姓名,", currentHash.getUid(), currentHash.getName(), name);
                    customerHashBo.buildNameRelatedData();
                    needCheckHash[0] = true;
                });

        return needCheckHash[0];
    }

    /**
     * 保存新的hash记录
     *
     * @param customerHashBo 保存了客户当前数据的bo，例：uid + 手机号 + 身份证 + 姓名
     */
    private void saveCustomerHash(CustomerInfoBo customerHashBo) {


        // 根据手机号、身份证、姓名填充hash值
        customerHashBo.buildMobileCertificateNoNameHash();

        CustomerHash customerHash = new CustomerHash();
        BeanUtils.copyProperties(customerHashBo, customerHash);

        // 保存hash数据
        int num = customerHashRepo.save(customerHash);

        // 保存失败，抛异常
        if (num != 1) {
            throw new CjjClientException(400, "保存客户hash值失败");
        }
    }

    /**
     * 根据 md5 获取撞库数据
     *
     * @param md5  上游传的hash值
     * @param type hash类型
     * @return 返回转换后的dto
     */
    @Override
    public List<CustomerHash> getCustomerHashByMd5(String md5, String type) {
        // 根据type匹配hash的类型枚举
        HashTypeEnum hashType = HashTypeEnum.valueOfByType(type);
        // 如果hash类型无匹配
        if (Objects.isNull(hashType)) {
            throw new CjjClientException(1001, "撞库类型不匹配");
        }

        // 根据type + md5查询数据，可能有多条
        return customerHashRepo.findHahByHashTypeAndMd5(md5, hashType);
    }
}
