package cn.caijiajia.lendengine.lendapply.service.proxyroute;

import cn.caijiajia.lendengine.bo.IpConfigBo;
import cn.caijiajia.lendengine.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 代理IP路由
 *
 * @author 付晓飞
 * @date 2024/3/11 3:20 下午
 */
@Slf4j
@Service
public class IpProxyRouteService {

    @Autowired
    private Configs configs;

    /**
     * 获取随机的IP地址
     * 支持IPV4/IPV6
     *
     * @return 随机IP地址
     */
    public String queryRandomIp(String assetBank) {
        Map<String, Map<String, IpConfigBo>> proxyIpConfig = configs.getProxyIpConfig();
        Map<String, IpConfigBo> stringIpConfigBoMap = proxyIpConfig.get(assetBank);
        if (MapUtils.isEmpty(stringIpConfigBoMap)) {
            return null;
        }
        int ipCode = (int) (Math.random() * stringIpConfigBoMap.keySet().size());
        IpConfigBo ipConfigBo = stringIpConfigBoMap.get(String.valueOf(ipCode));
        // 全量地址随机
        if (null != ipConfigBo && CollectionUtils.isNotEmpty(ipConfigBo.getIpList())) {
            return getRandomIp(ipConfigBo.getIpList());
        }
        // 地址段随机
        String randomIp = String.format(ipConfigBo.getIp(), getIpSuffix(ipConfigBo.getIp(), ipConfigBo.getStart(), ipConfigBo.getEnd()));
        log.info("获取随机的IP地址:{}", randomIp);
        return randomIp;
    }


    /**
     * 随机生成一个16进制
     *
     * @param min 起始16进制
     * @param max 终止16进制
     * @return 随机16进制
     */
    private String getDecimalHex(String min, String max) {
        int minInt = Integer.parseInt(min, 16);
        int maxInt = Integer.parseInt(max, 16);
        Random random = new Random();
        int randomInt = random.nextInt(maxInt - minInt + 1) + minInt;
        return Integer.toHexString(randomInt);
    }

    /**
     * 随机生成一个10进制
     *
     * @param min 起始10进制
     * @param max 终止10进制
     * @return 随机10进制
     */
    private String getDecimalBase(String min, String max) {
        int maxInt = Integer.parseInt(max);
        int minInt = Integer.parseInt(min);
        Random random = new Random();
        return String.valueOf(random.nextInt(maxInt - minInt + 1) + minInt);
    }

    /**
     * 是否为IPV6
     *
     * @return true ：是IPV6 false：不是IPV6
     */
    private boolean isIpV6(String ip) {
        if (StringUtils.isNotEmpty(ip)) {
            return ip.contains(":");
        }
        log.error("获取随机域名时，域名为空异常");
        return false;
    }

    /**
     * 随机生成一个域名后缀
     *
     * @param ip  ip地址
     * @param min 起始
     * @param max 终止
     * @return 域名后缀
     */
    private String getIpSuffix(String ip, String min, String max) {
        if (isIpV6(ip)) {
            return getDecimalHex(min, max);
        }
        return getDecimalBase(min, max);
    }

    /**
     * 随机获取一个全地址IP
     *
     * @param ipList ip地址集合
     * @return 随机IP
     */
    private String getRandomIp(List<String> ipList) {
        return ipList.get((int) (Math.random() * ipList.size()));
    }
}
