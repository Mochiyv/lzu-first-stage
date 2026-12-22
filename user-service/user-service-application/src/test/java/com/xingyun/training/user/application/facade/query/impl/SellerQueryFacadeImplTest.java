package com.xingyun.training.user.application.facade.query.impl;

import com.xingyun.training.user.application.facade.domain.SellerDomainFacade;
import com.xingyun.training.user.client.domain.response.seller.SellerResponse;
import com.xingyun.training.user.common.enums.account.UserStatusEnum;
import com.xingyun.training.user.common.exception.BizException;
import com.xingyun.training.user.common.exception.UserServiceErrorCode;
import com.xingyun.training.user.domain.aggregate.seller.root.Seller;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p> @description 单元测试：SellerQueryFacadeImplTest，按 AAA（Arrange / Act / Assert）组织。
 *
 * @author : 训练项目组
 * @date : 2026-12-22
 **/
class SellerQueryFacadeImplTest {

    private final SellerDomainFacade sellerDomainFacade = mock(SellerDomainFacade.class);
    private final SellerQueryFacadeImpl facade = new SellerQueryFacadeImpl(sellerDomainFacade);

    @Test
    void shouldMapSellerDetailToResponseWithMaskedPhone() {
        // Arrange
        Seller seller = buildSeller(1L, 11L, "李四", "13800000002",
                "兰州优选旗舰店", UserStatusEnum.ENABLED);
        when(sellerDomainFacade.getById(1L)).thenReturn(seller);

        // Act
        SellerResponse response = facade.detail(1L);

        // Assert
        assertEquals(1L, response.getSellerId());
        assertEquals(11L, response.getAccountId());
        assertEquals("李四", response.getName());
        assertEquals("138****0002", response.getPhone());
        assertEquals("兰州优选旗舰店", response.getShopName());
        assertEquals(UserStatusEnum.ENABLED.getCode(), response.getStatus());
        verify(sellerDomainFacade).getById(1L);
    }

    @Test
    void shouldPropagateSellerNotFoundWhenDetailMissing() {
        // Arrange
        when(sellerDomainFacade.getById(99L))
                .thenThrow(new BizException(UserServiceErrorCode.SELLER_NOT_FOUND));

        // Act
        BizException ex = assertThrows(BizException.class, () -> facade.detail(99L));

        // Assert
        assertEquals(UserServiceErrorCode.SELLER_NOT_FOUND.getCode(), ex.getCode());
        verify(sellerDomainFacade).getById(99L);
    }

    /**
     * 构造测试用的卖家聚合根。
     */
    private Seller buildSeller(Long id, Long accountId, String name, String phone,
                               String shopName, UserStatusEnum status) {
        Seller entity = new Seller();
        entity.setId(id);
        entity.getAccountInfo().setAccountId(accountId);
        entity.getSellerInfo().setName(name);
        entity.getSellerInfo().setPhone(phone);
        entity.getSellerInfo().setShopName(shopName);
        entity.getSellerInfo().setStatus(status);
        return entity;
    }
}
