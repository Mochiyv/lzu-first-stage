package com.xingyun.training.user.application.facade.domain.impl;

import com.xingyun.training.user.domain.aggregate.account.repository.AccountRepository;
import com.xingyun.training.user.domain.aggregate.seller.repository.SellerRepository;
import com.xingyun.training.user.domain.aggregate.seller.root.Seller;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * <p> @description 单元测试：SellerDomainFacadeImplTest，按 AAA（Arrange / Act / Assert）组织。
 *
 * @author : 训练项目组
 * @date : 2026-12-22
 **/
class SellerDomainFacadeImplTest {

    private final SellerRepository sellerRepository = mock(SellerRepository.class);
    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final SellerDomainFacadeImpl facade = new SellerDomainFacadeImpl(sellerRepository, accountRepository);

    @Test
    void shouldDelegateCreateToRepository() {
        // Arrange
        Seller seller = new Seller();
        when(sellerRepository.save(seller)).thenReturn(seller);

        // Act
        Seller result = facade.create(seller);

        // Assert
        assertSame(seller, result);
        verify(sellerRepository).save(seller);
        verifyNoInteractions(accountRepository);
    }
}
