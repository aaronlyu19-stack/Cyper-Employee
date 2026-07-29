package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.ContactPermissionMapper;
import cn.caijiajia.customercenter.customer.po.ContactPermission;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 号码服务权限表操作类
 *
 * @author 黄士民
 * @date 2024/6/18 14:15
 */
@Repository
public class ContactPermissionRepo extends BaseRepository<ContactPermission, ContactPermissionMapper> {

    /**
     * 查询请求的系统有哪些号码类型的查询权限
     *
     * @param querySystem 系统权限
     * @param valid       是否有效
     * @return
     */
    public List<ContactPermission> selectByAuthorizedSystemAndValid(String querySystem, boolean valid) {
        Condition<ContactPermission> condition = new Condition<>(ContactPermission.class);
        condition.and()
                .andEqual(ContactPermission::getAuthorizedSystem, querySystem)
                .andEqual(ContactPermission::getValid, valid);
        return findAllByConditionHints(condition, null);
    }

    /**
     * 将系统的权限变更为无效
     *
     * @param valid            是否有效
     * @param authorizedSystem 系统名称
     */
    public void updateValidByAuthorizedSystem(boolean valid, String authorizedSystem) {
        ContactPermission contactPermission = new ContactPermission();
        contactPermission.setValid(valid);
        Condition<ContactPermission> condition = new Condition<>(ContactPermission.class);
        condition.and()
                .andEqual(ContactPermission::getAuthorizedSystem, authorizedSystem);

        updateByHints(contactPermission, condition, null);
    }
}
