package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.innersso.feignclient.InnerssoUserFeignClientV2;
import cn.caijiajia.innersso.feignclient.InnerssoVoFeignClient;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.innersso.vo.User;
import cn.caijiajia.web.vo.TreeNode;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @description: 调用用户信息
 * @author: xiajiyun
 * @createDate: 2021-07-03 2:21 下午
 */
@Slf4j
@Service
public class InnerssoVoFeignClientProxy {

    @Autowired
    @Setter
    private InnerssoVoFeignClient innerssoVoFeignClient;
    @Autowired
    private InnerssoUserFeignClientV2 innerssoUserFeignClientV2;

    /**
     * 获取用户信息
     *
     * @param uid
     *              0d4eec05-d102-4be0-8d9f-210435252b7b 徐胜的
     *              5bf0a8c3-0cd6-4be8-99ba-a3c8701e10cf 夏
     *  风险管理中心	0649cd13-7472-4088-96ac-330bfe92d995 尤静1
     *  客户服务部	dd69fd4c-8d31-4669-b8b9-f788f57eb919 朱磊
     * @return
     */
    public User showUser(String uid) {
        Checker.checkAndThrowException(StringUtils.isBlank(uid), "userId不能为空");
        User user = innerssoVoFeignClient.showUser(uid);
        if (Objects.isNull(user)) {
            log.warn("获取不到用户信息, uid = {}", uid);
            Checker.throwClientException("获取不到用户信息");
        }
        return user;
    }

    /**
     * 获取部门信息
     *
     * @param orgId 部门id
     * @return
     */
    public Org showOrg(String orgId) {
        Org org = innerssoVoFeignClient.showOrg(orgId);
        if (Objects.isNull(org)) {
            log.warn("获取不到部门信息, orgId = {}", orgId);
            Checker.throwClientException("获取不到部门信息");
        }
        return org;
    }

    public List<Org> subOrg(List<String> orgNames) {
        List<Org> allOrgs = innerssoVoFeignClient.listOrg();
        List<String> orgIds = allOrgs.stream().filter(it -> orgNames.contains(it.getOrgName()))
                .map(it -> it.getOrgId()).collect(Collectors.toList());
        List<Org> orgs = Lists.newArrayList();
        orgIds.forEach(it -> orgs.addAll(innerssoVoFeignClient.listImmSubOrg(it)));
        return orgs;
    }

    public Org findByOrgName(String orgName) {
        List<Org> allOrgs = innerssoVoFeignClient.listOrg();
        return allOrgs.stream().filter(it -> it.getOrgName().equals(orgName)).findFirst().orElse(null);
    }

    public List<Org> findOrgs(List<String> orgNames) {
        List<Org> allOrgs = innerssoVoFeignClient.listOrg();
        return allOrgs.stream().filter(it -> orgNames.contains(it.getOrgName())).collect(Collectors.toList());
    }

    public List<Org> findOrgsById(List<String> orgId){
        List<Org> allOrgs = innerssoVoFeignClient.listOrg();
        return allOrgs.stream().filter(it -> orgId.contains(it.getOrgId())).collect(Collectors.toList());
    }

    public List<Org> getAllOrgs(){
        return innerssoVoFeignClient.listOrg();
    }

    /**
     * 获取用户部门信息
     *
     * @param uid
     * @return
     */
    public Org getUserDepartment(String uid) {
        User user = showUser(uid);
        return showOrg(user.getOrgId());
    }

    /**
     * 获取用户部门信息，不抛出异常
     *
     * @param uid
     * @return
     */
    public Org getUserOrg(String uid) {
        try {
            return getUserDepartment(uid);
        } catch (Exception e) {
            log.warn("uid = {}, 获取用户部门信息，异常；", uid, e);
            return null;
        }
    }

    /**
     * 获取用户信息
     *
     * @param userName 登陆的账号
     * @return
     */
    public TreeNode getUserByUsername(String userName) {
        if (StringUtils.isBlank(userName)) {
            log.info("userName is null");
            return null;
        }
        return innerssoUserFeignClientV2.showUserByUsername(userName);
    }

    /**
     * 获取用户id
     * @param userName 登陆的账号
     * @return
     */
    public String getUserIdByUsername(String userName) {
        try {
            TreeNode treeNode = getUserByUsername(userName);
            if (Objects.isNull(treeNode)) {
                return Constants.EMPTY;
            }
            return treeNode.getId();
        } catch (Exception e) {
            log.warn("获取用户id异常：", e);
            return Constants.EMPTY;
        }
    }

    public Org getUserOrgByUserName(String userName){
        TreeNode treeNode = getUserByUsername(userName);
        if (Objects.isNull(treeNode)) {
            return null;
        }
        String orgId = StringUtils.isNotBlank(treeNode.getAttribute("orgId")) ?
                treeNode.getAttribute("orgId") : Constants.EMPTY;
        List<Org> orgList = getAllOrgs();
        Optional<Org> optional = orgList.stream().filter(it -> it.getOrgId().equals(orgId)).findFirst();
        return optional.orElse(null);
    }

}
