package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.AddressCodeMapper;
import cn.caijiajia.customercenter.customer.po.AddressCode;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * @author zhangnenghua
 * @create 2025/3/5 19:19
 */
@Repository
public class DivisionCodeMappingRepo  extends BaseRepository<AddressCode, AddressCodeMapper> {



    /**
     * 根据条件获取地址代码列表
     *
     * @param build 包含查询条件的地址代码对象，用于指定查询的地址代码或父代码
     * @param hints 查询提示对象，用于提供额外的查询参数或设置
     * @return 地址代码列表如果查询结果为空，则返回空列表
     */
    public List<AddressCode> getAddressCodeList(AddressCode build, Hints<AddressCode> hints) {
        // 创建一个针对AddressCode类的条件对象
        Condition<AddressCode> condition = new Condition<>(AddressCode.class);

        // 如果build对象中的代码不为空，则添加代码等于build对象代码的查询条件
        if (StringUtils.isNotBlank(build.getCode())){
            condition.and().andEqual(AddressCode::getCode,build.getCode());
        }

        // 如果build对象中的父代码不为空，则添加父代码等于build对象父代码的查询条件
        if (StringUtils.isNotBlank(build.getParentCode())){
            condition.and().andEqual(AddressCode::getParentCode,build.getParentCode());
        }

        // 如果build对象中的类型不为空，则添加代码等于build对象代码的查询条件
        if (StringUtils.isNotBlank(build.getCodeType())){
            condition.and().andEqual(AddressCode::getCodeType,build.getCodeType());
        }

        // 使用上述条件和提示从数据库中查询所有符合条件的地址代码列表
        List<AddressCode> addressCodeList = this.baseMapper.findAllByConditionHints(condition,hints);

        // 如果查询结果不为空，则返回查询结果列表；否则返回一个空列表
        if (CollectionUtils.isNotEmpty(addressCodeList)) {
            return addressCodeList;
        } else {
            return Collections.emptyList();
        }
    }
}
