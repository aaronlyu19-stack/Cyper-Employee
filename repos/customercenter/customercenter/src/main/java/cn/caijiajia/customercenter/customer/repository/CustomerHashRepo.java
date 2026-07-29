package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.customer.mapper.CustomerHashMapper;
import cn.caijiajia.customercenter.customer.po.CustomerHash;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 哈希撞库表的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerHashRepo extends BaseRepository<CustomerHash, CustomerHashMapper> {


    /**
     * 根据用户ID查找对应的客户哈希信息。
     *
     * @param uid 用户的唯一标识符。
     * @return 返回匹配的客户哈希信息，如果没有找到则返回null。
     */
    public CustomerHash findHashByUid(String uid) {
        Condition<CustomerHash> condition = new Condition<>(CustomerHash.class);
        condition.and()
                .andEqual(CustomerHash::getUid, uid);
        return findOne(condition);
    }

    /**
     * 根据hash类型，匹配数据库的数据
     *
     * @param md5      上游传的hash值
     * @param hashType hash类型
     * @return 返回所有匹配的数据
     */
    public List<CustomerHash> findHahByHashTypeAndMd5(String md5, HashTypeEnum hashType) {
        Condition<CustomerHash> condition = new Condition<>(CustomerHash.class);
        QueryCondition<CustomerHash> queryCondition = condition.and();
        switch (hashType) {
            case MOBILE_MD5:
                queryCondition.andEqual(CustomerHash::getMobileMd5, md5);
                break;
            case CERTIFICATE_NO_MD5:
                queryCondition.andEqual(CustomerHash::getCertificateNoMd5, md5);
                break;
            case MOBILE_CERTIFICATE_NO_MD5:
                queryCondition.andEqual(CustomerHash::getMobileCertificateNoMd5, md5);
                break;
            case CERTIFICATE_NO_MOBILE_MD5:
                queryCondition.andEqual(CustomerHash::getCertificateNoMobileMd5, md5);
                break;
            case NAME_MOBILE_MD5:
                queryCondition.andEqual(CustomerHash::getNameMobileMd5, md5);
                break;
            case NAME_CERTIFICATE_NO_MD5:
                queryCondition.andEqual(CustomerHash::getNameCertificateNoMd5, md5);
                break;
            case MOBILE_CERTIFICATE_NO_NAME_MD5:
                queryCondition.andEqual(CustomerHash::getMobileCertificateNoNameMd5, md5);
                break;
            case CERTIFICATE_NO_SHA256:
                queryCondition.andEqual(CustomerHash::getCertificateNoSha256, md5);
                break;
            case MOBILE_SHA256:
                queryCondition.andEqual(CustomerHash::getMobileSha256, md5);
                break;
            default:
                throw new CjjClientException(1001, "撞库类型不匹配");
        }

        return findAllByCondition(condition);
    }
}
