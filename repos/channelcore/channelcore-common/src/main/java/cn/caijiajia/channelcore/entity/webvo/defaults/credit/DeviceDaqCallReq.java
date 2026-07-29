package cn.caijiajia.channelcore.entity.webvo.defaults.credit;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeviceDaqCallReq {

    private String callDirection;

    private String callPhone;

    private String callTime;

    private String name;

    private String duration;

}
