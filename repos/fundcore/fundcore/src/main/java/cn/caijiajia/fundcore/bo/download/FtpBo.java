package cn.caijiajia.fundcore.bo.download;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FtpBo {

    private String host;

    private Integer port;

    private String userName;

    private String password;

    private String dir;

    private String encoding;
}
