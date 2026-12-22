package com.xingyun.training.user.infrastructure.db.repository;

import com.xingyun.training.user.common.enums.account.UserStatusEnum;
import com.xingyun.training.user.common.exception.BizException;
import com.xingyun.training.user.common.exception.UserServiceErrorCode;
import com.xingyun.training.user.domain.aggregate.BaseEntity;
import com.xingyun.training.user.domain.aggregate.seller.root.Seller;
import com.xingyun.training.user.infrastructure.db.entity.SellerPO;
import com.xingyun.training.user.infrastructure.db.mapper.SellerMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * <p> @description 单元测试：SellerRepositoryImplTest，按 AAA（Arrange / Act / Assert）组织。
 *
 * @author : 训练项目组
 * @date : 2026-12-22
 **/
class SellerRepositoryImplTest {

    private static final long SELLER_ID = 10L;
    private static final long ACCOUNT_ID = 100L;

    private final SellerMapper sellerMapper = mock(SellerMapper.class);
    private final SellerRepositoryImpl repository = new SellerRepositoryImpl(sellerMapper);

    @Test
    void shouldSaveSellerAndBackfillIdAndAuditFields() {
        // Arrange
        when(sellerMapper.insert(any(SellerPO.class))).thenAnswer(invocation -> {
            SellerPO po = invocation.getArgument(0);
            po.setId(SELLER_ID);
            return 1;
        });
        Seller seller = new Seller();
        seller.getAccountInfo().setAccountId(ACCOUNT_ID);
        seller.getSellerInfo().setName("李四");
        seller.getSellerInfo().setPhone("13800000002");
        seller.getSellerInfo().setShopName("兰州优选旗舰店");
        seller.getSellerInfo().setStatus(UserStatusEnum.ENABLED);

        // Act
        Seller saved = repository.save(seller);

        // Assert
        ArgumentCaptor<SellerPO> captor = ArgumentCaptor.forClass(SellerPO.class);
        verify(sellerMapper).insert(captor.capture());
        SellerPO po = captor.getValue();
        assertEquals(ACCOUNT_ID, po.getAccountId());
        assertEquals("李四", po.getName());
        assertEquals("13800000002", po.getPhone());
        assertEquals("兰州优选旗舰店", po.getShopName());
        assertEquals(UserStatusEnum.ENABLED.getCode(), po.getStatus());
        assertEquals(BaseEntity.INITIAL_VERSION, po.getVersion());
        assertNotNull(po.getCreatedAt());
        assertNotNull(po.getUpdatedAt());

        assertEquals(SELLER_ID, saved.getId());
        assertEquals(SELLER_ID, saved.getSellerInfo().getSellerId());
        assertEquals(po.getCreatedAt(), saved.getCreatedAt());
        assertEquals(po.getUpdatedAt(), saved.getUpdatedAt());
        assertEquals(po.getVersion(), saved.getVersion());
    }

    @Test
    void shouldRejectSaveWhenSellerAlreadyHasId() {
        // Arrange
        Seller seller = new Seller();
        seller.setId(SELLER_ID);

        // Act
        BizException ex = assertThrows(BizException.class, () -> repository.save(seller));

        // Assert
        assertEquals(UserServiceErrorCode.PARAM_ERROR.getCode(), ex.getCode());
        verifyNoInteractions(sellerMapper);
    }

    @Test
    void shouldRejectSaveWhenSellerIsNull() {
        // Act
        BizException ex = assertThrows(BizException.class, () -> repository.save(null));

        // Assert
        assertEquals(UserServiceErrorCode.PARAM_ERROR.getCode(), ex.getCode());
        verifyNoInteractions(sellerMapper);
    }
}
