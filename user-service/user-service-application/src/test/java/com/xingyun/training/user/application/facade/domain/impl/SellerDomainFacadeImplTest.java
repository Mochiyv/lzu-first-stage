package com.xingyun.training.user.application.facade.domain.impl;

import com.xingyun.training.user.common.enums.account.UserStatusEnum;
import com.xingyun.training.user.common.enums.account.UserTypeEnum;
import com.xingyun.training.user.common.exception.BizException;
import com.xingyun.training.user.common.exception.UserServiceErrorCode;
import com.xingyun.training.user.domain.aggregate.account.repository.AccountRepository;
import com.xingyun.training.user.domain.aggregate.account.root.Account;
import com.xingyun.training.user.domain.aggregate.seller.repository.SellerRepository;
import com.xingyun.training.user.domain.aggregate.seller.root.Seller;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    private static final long SELLER_ID = 1L;
    private static final long ACCOUNT_ID = 10L;

    private final SellerRepository sellerRepository = mock(SellerRepository.class);
    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final SellerDomainFacadeImpl facade = new SellerDomainFacadeImpl(sellerRepository, accountRepository);

    /**
     * 构造测试用的卖家聚合根。
     */
    private Seller seller(Long sellerId, Long accountId) {
        Seller seller = new Seller();
        seller.setId(sellerId);
        seller.getAccountInfo().setAccountId(accountId);
        seller.getSellerInfo().setName("李四");
        seller.getSellerInfo().setPhone("13800000002");
        seller.getSellerInfo().setShopName("兰州优选旗舰店");
        seller.getSellerInfo().setStatus(UserStatusEnum.ENABLED);
        return seller;
    }

    /**
     * 构造测试用的账号聚合根。
     */
    private Account account(Long id, Long accountId, String accountName) {
        Account account = new Account();
        account.setId(id);
        account.getAccountInfo().setAccountId(accountId);
        account.getAccountInfo().setAccount(accountName);
        account.getAccountInfo().setName("账号名称");
        account.getAccountInfo().setRole(UserTypeEnum.SELLER);
        return account;
    }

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

    @Test
    void shouldReturnEnrichedSellerById() {
        // Arrange
        Seller seller = seller(SELLER_ID, ACCOUNT_ID);
        Account account = account(ACCOUNT_ID, ACCOUNT_ID, "seller10");
        when(sellerRepository.findById(SELLER_ID)).thenReturn(Optional.of(seller));
        when(accountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.of(account));

        // Act
        Seller result = facade.getById(SELLER_ID);

        // Assert
        assertSame(seller, result);
        assertSame(account.getAccountInfo(), result.getAccountInfo());
        verify(sellerRepository).findById(SELLER_ID);
        verify(accountRepository).findById(ACCOUNT_ID);
    }

    @Test
    void shouldThrowWhenSellerIdNotFound() {
        // Arrange
        when(sellerRepository.findById(SELLER_ID)).thenReturn(Optional.empty());

        // Act
        BizException ex = assertThrows(BizException.class, () -> facade.getById(SELLER_ID));

        // Assert
        assertEquals(UserServiceErrorCode.SELLER_NOT_FOUND.getCode(), ex.getCode());
        verify(sellerRepository).findById(SELLER_ID);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void shouldSkipAccountLookupWhenSellerHasNoAccountId() {
        // Arrange
        Seller seller = seller(SELLER_ID, null);
        when(sellerRepository.findById(SELLER_ID)).thenReturn(Optional.of(seller));

        // Act
        Seller result = facade.getById(SELLER_ID);

        // Assert
        assertSame(seller, result);
        verify(sellerRepository).findById(SELLER_ID);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void shouldKeepMinimalAccountInfoWhenAccountMissing() {
        // Arrange
        Seller seller = seller(SELLER_ID, ACCOUNT_ID);
        when(sellerRepository.findById(SELLER_ID)).thenReturn(Optional.of(seller));
        when(accountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.empty());

        // Act
        Seller result = facade.getById(SELLER_ID);

        // Assert
        assertEquals(ACCOUNT_ID, result.getAccountInfo().getAccountId());
        assertNull(result.getAccountInfo().getAccount());
        verify(accountRepository).findById(ACCOUNT_ID);
    }

    @Test
    void shouldReturnEnrichedSellerByAccountId() {
        // Arrange
        Seller seller = seller(SELLER_ID, ACCOUNT_ID);
        Account account = account(ACCOUNT_ID, ACCOUNT_ID, "seller10");
        when(sellerRepository.findByAccountId(ACCOUNT_ID)).thenReturn(Optional.of(seller));
        when(accountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.of(account));

        // Act
        Seller result = facade.getByAccountId(ACCOUNT_ID);

        // Assert
        assertSame(seller, result);
        assertSame(account.getAccountInfo(), result.getAccountInfo());
        verify(sellerRepository).findByAccountId(ACCOUNT_ID);
        verify(accountRepository).findById(ACCOUNT_ID);
    }

    @Test
    void shouldThrowWhenSellerAccountIdNotFound() {
        // Arrange
        when(sellerRepository.findByAccountId(ACCOUNT_ID)).thenReturn(Optional.empty());

        // Act
        BizException ex = assertThrows(BizException.class, () -> facade.getByAccountId(ACCOUNT_ID));

        // Assert
        assertEquals(UserServiceErrorCode.SELLER_NOT_FOUND.getCode(), ex.getCode());
        verify(sellerRepository).findByAccountId(ACCOUNT_ID);
        verifyNoInteractions(accountRepository);
    }
}
