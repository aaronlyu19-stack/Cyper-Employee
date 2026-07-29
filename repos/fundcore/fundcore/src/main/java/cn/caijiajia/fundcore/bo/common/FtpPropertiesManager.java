package cn.caijiajia.fundcore.bo.common;

import lombok.*;

/**
 * FTP参数配置
 *
 * @Author wangjingyuan
 * @Date 2019-04-25 10:55
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FtpPropertiesManager {

    /**
     * 服务器名称
     */
    private String hostName;

    /**
     * 端口号
     */
    private Integer port;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 密码
     */
    private String password;

}
