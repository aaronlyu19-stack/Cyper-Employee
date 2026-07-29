package cn.caijiajia.hbloandeal.bo.lendv2;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.jetbrains.annotations.NotNull;

import java.text.Collator;
import java.util.Comparator;

/**
 * 居住地
 *
 * @author sjh
 * @date 2022/4/24 2:33 PM
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResidenceAddressBo implements Comparable<ResidenceAddressBo>{
    @ApiModelProperty("省")
    private String province;

    @ApiModelProperty("市")
    private String city;

    @ApiModelProperty("区")
    private String area;

    @ApiModelProperty("街道")
    private String subArea;

    @Override
    public String toString() {
        StringBuilder location = new StringBuilder();
        if (province != null) {
            location.append(province);
        }

        if (city != null) {
            location.append(" | ").append(city);
        }

        if (area != null) {
            location.append(" | ").append(area);
        }
        if (subArea != null) {
            location.append(" | ").append(subArea);
        }
        return location.toString();
    }

    @Override
    public int compareTo(@NotNull ResidenceAddressBo other) {
        Comparator<Object> chinaCmp = Collator.getInstance(java.util.Locale.CHINA);
        //1.比较省份
        int prov = chinaCmp.compare(this.province, other.province);
        if (prov == 0) {
            //2.相等时比较市
            int city = chinaCmp.compare(this.city, other.city);
            if (city == 0) {
                //相等时比较区
                return chinaCmp.compare(this.area, other.area);
            } else {
                return city;
            }
        } else {
            return prov;
        }
    }
}
