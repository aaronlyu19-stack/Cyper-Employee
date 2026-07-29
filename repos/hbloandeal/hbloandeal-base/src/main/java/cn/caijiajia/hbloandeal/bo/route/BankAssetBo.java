package cn.caijiajia.hbloandeal.bo.route;

import lombok.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Created by chencheng on 2018/4/8.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankAssetBo {

    private String bank;
    private String assetId;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        BankAssetBo bankAssetBo = (BankAssetBo) o;

        return new EqualsBuilder()
                .append(bank, bankAssetBo.bank)
                .append(assetId, bankAssetBo.assetId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(bank)
                .append(assetId)
                .toHashCode();
    }
}
