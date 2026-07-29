package cn.caijiajia.channelcore.components.common.sftp;


import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.ObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;

/**
 * SftpSessionFactory
 *
 * @author admin
 * @date 17/6/21
 */
@Slf4j
public class CacheSftpSessionFactory {

    private ObjectPool<SftpSession> pool;

    /**
     * 获取链接工厂
     *
     * @param username username
     * @param password password
     * @param host     host
     * @param port     port
     * @param maxTotal maxTotal
     * @param maxIdle  maxIdle
     * @param minIdle  minIdle
     */
    public CacheSftpSessionFactory(String username, String password, String host, int port, int maxTotal, int maxIdle, int minIdle) {
        GenericObjectPoolConfig config = new GenericObjectPoolConfig();

        config.setMaxWaitMillis(30 * 1000);
        config.setMaxIdle(maxIdle);
        config.setMaxTotal(maxTotal);
        config.setMinIdle(minIdle);

        pool = new GenericObjectPool<>(new SftpSessionFactory(username, password, host, port), config);
    }

    /**
     * 获取链接
     *
     * @return SftpSession
     */
    public SftpSession getSftpSession() {
        try {
            SftpSession sftpSession = pool.borrowObject();

            if (sftpSession.isOpen()) {
                return sftpSession;
            }

            pool.invalidateObject(sftpSession);

            return getSftpSession();
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    /**
     * 归还链接
     *
     * @param sftpSession sftpSession
     */
    public void returnSession(SftpSession sftpSession) {
        try {
            pool.returnObject(sftpSession);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }
}
