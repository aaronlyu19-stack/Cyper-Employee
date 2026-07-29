package cn.caijiajia.user.controller;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.consumer.DeleteUserConsumer;
import cn.caijiajia.user.consumer.DouyinSiXinConsumer;
import cn.caijiajia.user.consumer.MsgQueueConsumer;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.dao.UserRegistryDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserTemp1;
import cn.caijiajia.user.job.*;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.service.UserDeletedBackupService;
import cn.caijiajia.user.service.UserRegisterDataFixService;
import cn.sunline.common.IPUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.beans.BeanMap;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
//@Profile({"local","dev","sit"})
@RestController
public class TestController {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private Configs configs;

    /**
     * @param jobName
     * @param config
     * @return
     */
    @RequestMapping(value = "/job/{jobName}", method = RequestMethod.GET)
    public void executeJob(@PathVariable("jobName") String jobName, JobConfig config) {
        JobExecutor jobExecutor = applicationContext.getBean(jobName, JobExecutor.class);
        jobExecutor.execute(JSON.toJSONString(config));
    }

    /**
     * @param jobName
     * @param config
     * @return
     */
    @RequestMapping(value = "/job/{jobName}", method = RequestMethod.POST)
    public void executeJobV2(@PathVariable("jobName") String jobName, @RequestBody JSONObject config) {
        JobExecutor jobExecutor = applicationContext.getBean(jobName, JobExecutor.class);
        jobExecutor.execute(JSON.toJSONString(config));
    }

    /**
     * 获取配置信息
     * @return
     */
    @GetMapping(value = "/configs")
    public Map<String, Object> getConfigs(){
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("configs", configs);
        hashMap.put("hostname", IPUtils.getInet4Address());
        return hashMap;
    }


    /**
     * 获取配置信息
     * @return
     */
    @PostMapping(value = "/configs")
    public Map<String, Object> postConfigs(@RequestBody String req){
        JSONArray keys = JSON.parseArray(req);
        if (Objects.isNull(keys) || keys.isEmpty()){
            return getConfigs();
        }
        Map<String, Object> configs = getConfigs();

        Map<String, Object> hashMap = new HashMap<>();
        BeanMap beanMap = BeanMap.create(this.configs);
        keys.forEach(k->{
            hashMap.put(k.toString(), beanMap.get(k));
        });
        configs.put("configs", hashMap);
        return configs;
    }

    @Autowired
    private AvatarUserFetcherJob avatarUserFetcherJob;

    @PostMapping("/testAvatar")
    public void testAvatar(@RequestBody UserTemp1 userTemp1) {
        avatarUserFetcherJob.testTask(userTemp1);
    }

    @Autowired
    private MsgQueueConsumer msgQueueConsumer;

    @PostMapping("/testHandleCloseAccountMsg")
    public void testHandleCloseAccountMsg(@RequestBody Map<String, Object> messages){
        msgQueueConsumer.handleCloseAccountMsg(messages);
    }

    @Autowired
    private FetcherWeixinUnionIdJob fetcherWeixinUnionIdJob;

    @PostMapping("/testFetcherWeixinUnionIdJob")
    public void testFetcherWeixinUnionIdJob(@RequestBody JSONObject jsonObject) {
        String json;
        if (jsonObject == null || jsonObject.isEmpty()) {
            json = "{\n" +
//                "    \"startRangeValue\": \"2271204\",\n" +
                    "    \"endRangeValue\": \"2271204\",\n" +
                    "    \"limitCount\": 20,\n" +
                    "    \"shardingTotal\": 1,\n" +
                    "    \"concurrentSize\": 32,\n" +
                    "    \"shardingItem\": 0\n" +
                    "}";
        }else{
            json = jsonObject.toJSONString();
        }
        ShardingContext context = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        fetcherWeixinUnionIdJob.execute(context, json);

    }

    @Autowired
    private DouyinSiXinConsumer douyinSiXinConsumer;

    @PostMapping("/testDouyinSiXinConsumer")
    public void testDouyinSiXinConsumer(@RequestBody String body) {
        douyinSiXinConsumer.receiveDouyinSiXinMsg(body);
    }


    @Autowired
    private UserDeletedBackupService userDeletedBackupService;

    /**
     * userDelTransferToUserDeletedBackup
     */
    @PutMapping("/userDelTransferToUserDeletedBackup")
    public void userDelTransferToUserDeletedBackup() {
        userDeletedBackupService.userDelTransferToUserDeletedBackup();
    }

    @Autowired
    private DeleteUserConsumer deleteUserConsumer;

    /**
     * testDeleteUser
     * @param uid ui
     */
    @DeleteMapping("/testDeleteUser")
    public void testDeleteUser(@RequestParam("uid") String uid) {
        Map<String, String> req = new HashMap<>();
        req.put("uid", uid);
        req.put("operatorUid", "operatorUid");
        deleteUserConsumer.receiveDeleteUserMsg(req);
    }

    @Autowired
    private UserNewLogicCheckJob userNewLogicCheckJob;

    @PostMapping("userNewLogicCheckJob")
    public void transferUserJob(@RequestBody JSONObject jsonObject) {
        ShardingContext context = ShardingContext.builder()
                .shardingTotal(jsonObject.getInteger("shardingTotal"))
                .shardingItem(jsonObject.getInteger("shardingItem"))
                .build();
        JobResult execute = userNewLogicCheckJob.execute(context, jsonObject.toJSONString());
    }


    @Autowired
    private UserDao userDao;

    /**
     * 测试 findOneByMobile 方法
     * @param mobile 手机号
     * @return User 用户信息
     */
    @PostMapping("/test/findOneByMobile")
    public User testFindOneByMobile(@RequestParam("mobile") String mobile) {
        return userDao.findOneByMobile(mobile);
    }

    /**
     * 测试 findOne 方法
     * @param mobile 手机号
     * @return User 用户信息
     */
    @PostMapping("/test/findOne")
    public User testFindOne(@RequestParam("mobile") String mobile) {
        return userDao.findOne(mobile);
    }

    /**
     * 测试 findUidsByMobiles 方法
     * @param mobiles 手机号列表
     * @return List<String> 用户ID列表
     */
    @PostMapping("/test/findUidsByMobiles")
    public List<String> testFindUidsByMobiles(@RequestBody List<String> mobiles) {
        return userDao.findUidsByMobiles(mobiles);
    }

    /**
     * 测试 updateClosedUserMobile 方法
     * @param mobile 原手机号
     * @param newMobile 新手机号
     * @return int 更新结果
     */
    @PostMapping("/test/updateClosedUserMobile")
    public int testUpdateClosedUserMobile(@RequestParam("mobile") String mobile, @RequestParam("newMobile") String newMobile) {
        return userDao.updateClosedUserMobile(mobile, newMobile);
    }

    /**
     * 测试 findOneByMobileWithAllStatus 方法
     * @param mobile 手机号
     * @return User 用户信息
     */
    @PostMapping("/test/findOneByMobileWithAllStatus")
    public User testFindOneByMobileWithAllStatus(@RequestParam("mobile") String mobile) {
        return userDao.findOneByMobileWithAllStatus(mobile);
    }

    /**
     * 测试 closeAccountByMobileBatch 方法
     * @param mobiles 手机号列表
     * @return int 更新结果
     */
    @PostMapping("/test/closeAccountByMobileBatch")
    public int testCloseAccountByMobileBatch(@RequestBody List<String> mobiles) {
        return userDao.closeAccountByMobileBatch(mobiles);
    }

    /**
     * 测试 findClosedUserByMobile 方法
     * @param mobile 手机号
     * @return List<User> 用户信息列表
     */
    @PostMapping("/test/findClosedUserByMobile")
    public List<User> testFindClosedUserByMobile(@RequestParam("mobile") String mobile) {
        return userDao.findClosedUserByMobile(mobile);
    }

    /**
     * 测试 updateRegistedUserChangeMobile 方法
     * @param fromMobile 原手机号
     * @param toMobile 新手机号
     * @return int 更新结果
     */
    @PostMapping("/test/updateRegistedUserChangeMobile")
    public int testUpdateRegistedUserChangeMobile(@RequestParam("fromMobile") String fromMobile, @RequestParam("toMobile") String toMobile) {
        return userDao.updateRegistedUserChangeMobile(fromMobile, toMobile);
    }

    @Autowired
    private UserRegisterDataFixService userRegisterDataFixService;

    @PutMapping("/userRegisterDataFixService")
    public void userRegisterDataFix(@RequestParam(value = "start",required = false) Integer start, @RequestParam(value = "end",required = false) Integer end) {
        new Thread(() -> userRegisterDataFixService.dataFix(start, end)).start();
    }

    /**
     * 测试 updateRegistedUserApiReplace 方法
     * @param fromMobile 原手机号
     * @param toMobile 新手机号
     * @return int 更新结果
     */
    @PostMapping("/test/updateRegistedUserApiReplace")
    public int testUpdateRegistedUserApiReplace(@RequestParam("fromMobile") String fromMobile, @RequestParam("toMobile") String toMobile) {
        return userDao.updateRegistedUserApiReplace(fromMobile, toMobile);
    }

    /**
     * 测试 findLastChangeMobile 方法
     * @param mobile 手机号
     * @return String 最后更改的手机号
     */
    @PostMapping("/test/findLastChangeMobile")
    public String testFindLastChangeMobile(@RequestParam("mobile") String mobile) {
        return userDao.findLastChangeMobile(mobile);
    }

    /**
     * 测试 findByMobileLike 方法
     * @param likeMobile 模糊手机号
     * @return List<User> 用户信息列表
     */
    @PostMapping("/test/findByMobileLike")
    public List<User> testFindByMobileLike(@RequestParam("likeMobile") String likeMobile) {
        return userDao.findByMobileLike(likeMobile);
    }


    /**
     * 通过uid更新手机号、状态
     * @param uid uid
     * @param mobile mobile
     * @param status status
     */
    @PostMapping("/test/updateUserMobileAndStatusByUid")
    public void updateUserMobileAndStatusByUid(@RequestParam("uid") String uid, @RequestParam("mobile") String mobile, @RequestParam(value = "status", required = false) String status) {
        userDao.updateUserMobileAndStatusByUid(uid, mobile, status);
    }

    @Autowired
    private UserRegistryDao userRegistryDao;

    /**
     * 通过uid更新手机号、状态
     * @param uid uid
     * @param mobile mobile
     * @param status status
     */
    @PostMapping("/test/updateUserRegistryMobileAndStatusByUid")
    public void updateUserRegistryMobileAndStatusByUid(@RequestParam("uid") String uid, @RequestParam("mobile") String mobile, @RequestParam(value = "status", required = false) String status) {
        userRegistryDao.updateStatusByUid(status, uid);
        userRegistryDao.updateMobileByUid(uid, mobile);
    }

    @Resource(name = "userRedisClient")
    private RedisClient redisClient;

    /**
     * resetRedisValue
     * @param key key
     * @param value value
     * @param ttl ttl
     */
    @PutMapping("/resetRedisValue")
    public void resetRedisValue(@RequestParam("key") String key, @RequestParam("value") String value, @RequestParam("ttl") Long ttl) {
        redisClient.set(key, value);
        if (ttl != null) {
            redisClient.getRedisOps().expire(key, ttl, TimeUnit.MICROSECONDS);
        }
    }

    /**
     * deleteRedisKey
     * @param key key
     */
    @PutMapping("/deleteRedisKey")
    public void deleteRedisKey(@RequestParam("key") String key) {
        redisClient.delete(key);
    }

    /**
     * getRedisValue
     * @param key key
     * @return String
     */
    @GetMapping("/getRedisValue")
    public String getRedisValue(@RequestParam("key") String key){
        return redisClient.get(key);
    }

    @Autowired
    private DataMigrationIdProductionJob dataMigrationIdProductionJob;

    /**
     * 测试dataMigrationIdProductionJob
     * @param externalData externalData
     */
    @PostMapping("/dataMigrationIdProductionJob")
    public void dataMigrationIdProductionJob(@RequestBody String externalData) {
        dataMigrationIdProductionJob.execute(externalData);
    }

    @Autowired
    private RetryDataMigrationFailIdJob retryDataMigrationFailIdJob;
    /**
     * retryDataMigrationFailIdJob
     * @param externalData externalData
     */
    @PostMapping("/retryDataMigrationFailIdJob")
    public void retryDataMigrationFailIdJob(@RequestBody String externalData) {
        retryDataMigrationFailIdJob.execute(externalData);
    }
}
