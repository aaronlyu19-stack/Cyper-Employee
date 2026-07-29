package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountMappingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface AccountMappingRepository extends JpaRepository<AccountMappingEntity, Long> {

    AccountMappingEntity findByProductCdAndAssetIdAndChannel(String productCd, String assetId, String channel);

}