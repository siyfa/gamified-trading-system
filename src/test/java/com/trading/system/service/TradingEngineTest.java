package com.trading.system.service;

import com.trading.system.domain.*;
import com.trading.system.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TradingEngineTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private AssetRepository assetRepository;
    @Mock
    private PortfolioRepository portfolioRepository;
    @Mock
    private TradeHistoryRepository tradeHistoryRepository;
    private OrderBook orderBook;
    private GamificationService gamificationService;
    private RankingService rankingService;
    @Mock
    private UserRepository userRepository;

    private TradingEngine tradingEngine;
    private Portfolio portfolio;
    private Asset asset;
    private User user;

    @BeforeEach
    void setUp() {
        orderBook = new OrderBook();
        gamificationService = new GamificationService();
        rankingService = new RankingService(userRepository);
        tradingEngine = new TradingEngine(
                orderRepository, assetRepository, portfolioRepository,
                tradeHistoryRepository, orderBook, gamificationService,
                rankingService, userRepository
        );

        portfolio = new Portfolio("user1", 10000.0);
        asset = new Asset("asset1", "Test Asset", AssetType.STOCK, 100.0);
        user = new User("user1", "TestUser");

        lenient().when(portfolioRepository.findByUserId("user1")).thenReturn(Optional.of(portfolio));
        lenient().when(assetRepository.findById("asset1")).thenReturn(Optional.of(asset));
        lenient().when(userRepository.findById("user1")).thenReturn(Optional.of(user));
        lenient().when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // Default mock for findById - can be overridden in specific tests
        lenient().when(orderRepository.findById(anyString())).thenReturn(Optional.empty());
    }

    @Test
    void shouldCreatePendingOrderWhenFundsAreSufficient() {
        Order order = tradingEngine.processOrder("user1", "asset1", OrderType.BUY, 10, 100.0);

        assertNotNull(order);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(1000.0, order.getOrderValue()); // 10 * 100.0
        verify(orderRepository).save(order);
    }

    @Test
    void shouldThrowExceptionWhenAssetNotFound() {
        when(assetRepository.findById("invalid")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            tradingEngine.processOrder("user1", "invalid", OrderType.BUY, 10, 100.0);
        });
    }

    @Test
    void shouldThrowExceptionWhenInsufficientCash() {
        portfolio = new Portfolio("user1", 50.0);
        when(portfolioRepository.findByUserId("user1")).thenReturn(Optional.of(portfolio));

        assertThrows(IllegalArgumentException.class, () -> {
            tradingEngine.processOrder("user1", "asset1", OrderType.BUY, 10, 100.0);
        });
    }

    @Test
    void shouldThrowExceptionWhenInsufficientAssetsForSell() {
        // Portfolio has no assets, so sell should fail validation before order creation
        assertThrows(IllegalArgumentException.class, () -> {
            tradingEngine.processOrder("user1", "asset1", OrderType.SELL, 10, 100.0);
        });
        // Verify no order was created
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldRejectOrderWhenPriceTooLowForBuy() {
        // Price 50.0 is too low (more than 5% below asset price 100.0)
        Order order = tradingEngine.processOrder("user1", "asset1", OrderType.BUY, 10, 50.0);
        // Verify order was created as PENDING
        assertEquals(OrderStatus.PENDING, order.getStatus());
        
        // Mock repository to return the order when processing
        when(orderRepository.findById(order.getOrderId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Process the pending order which should reject it due to price
        tradingEngine.processPendingOrder(order.getOrderId());

        assertEquals(OrderStatus.REJECTED, order.getStatus());
        verify(orderRepository, atLeast(2)).save(order);
    }

    @Test
    void shouldRejectOrderWhenPriceTooHighForSell() {
        portfolio.addAsset("asset1", 10);
        // Price 200.0 is too high (more than 5% above asset price 100.0)
        Order order = tradingEngine.processOrder("user1", "asset1", OrderType.SELL, 10, 200.0);
        // Verify order was created as PENDING
        assertEquals(OrderStatus.PENDING, order.getStatus());
        
        // Mock repository to return the order when processing
        when(orderRepository.findById(order.getOrderId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Process the pending order which should reject it due to price
        tradingEngine.processPendingOrder(order.getOrderId());

        assertEquals(OrderStatus.REJECTED, order.getStatus());
        verify(orderRepository, atLeast(2)).save(order);
    }

    @Test
    void shouldFillOrderWhenPriceIsAcceptable() {
        Order order = tradingEngine.processOrder("user1", "asset1", OrderType.BUY, 10, 100.0);
        when(orderRepository.findById(order.getOrderId())).thenReturn(Optional.of(order));

        tradingEngine.processPendingOrder(order.getOrderId());

        assertEquals(OrderStatus.FILLED, order.getStatus());
        verify(tradeHistoryRepository).save(any(ContractNote.class));
        // Verify gems were awarded (check user state)
        verify(userRepository).findById("user1");
    }

    @Test
    void shouldMatchOrdersAndExecuteTrade() {
        // Create seller portfolio and user
        Portfolio sellerPortfolio = new Portfolio("user2");
        sellerPortfolio.addAsset("asset1", 10);
        User seller = new User("user2", "Seller");
        
        when(portfolioRepository.findByUserId("user2")).thenReturn(Optional.of(sellerPortfolio));
        when(userRepository.findById("user2")).thenReturn(Optional.of(seller));
        
        // Create sell order first and add to order book
        Order sellOrder = new Order("order2", "user2", "asset1", OrderType.SELL, 10, 100.0);
        orderBook.addOrder(sellOrder);
        when(orderRepository.findById("order2")).thenReturn(Optional.of(sellOrder));
        
        // Create buy order
        Order buyOrder = tradingEngine.processOrder("user1", "asset1", OrderType.BUY, 10, 100.0);
        when(orderRepository.findById(buyOrder.getOrderId())).thenReturn(Optional.of(buyOrder));

        tradingEngine.processPendingOrder(buyOrder.getOrderId());

        assertEquals(OrderStatus.FILLED, buyOrder.getStatus());
        assertEquals(OrderStatus.FILLED, sellOrder.getStatus());
        verify(tradeHistoryRepository, times(2)).save(any(ContractNote.class));
    }

    @Test
    void shouldDeductFeesFromBuyOrder() {
        double initialCash = portfolio.getCashBalance();
        Order order = tradingEngine.processOrder("user1", "asset1", OrderType.BUY, 10, 100.0);
        when(orderRepository.findById(order.getOrderId())).thenReturn(Optional.of(order));

        tradingEngine.processPendingOrder(order.getOrderId());

        double expectedCost = 10 * 100.0 * (1 + 0.001); // quantity * price * (1 + fee rate)
        assertEquals(initialCash - expectedCost, portfolio.getCashBalance(), 0.01);
    }

    @Test
    void shouldNotAwardGemsForRejectedOrder() {
        Order order = tradingEngine.processOrder("user1", "asset1", OrderType.BUY, 10, 50.0);
        when(orderRepository.findById(order.getOrderId())).thenReturn(Optional.of(order));

        tradingEngine.processPendingOrder(order.getOrderId());

        assertEquals(OrderStatus.REJECTED, order.getStatus());
        // Verify gems were NOT awarded (check user state unchanged)
        verify(userRepository, never()).findById(anyString());
    }

    @Test
    void shouldGetTradeHistory() {
        ContractNote note = new ContractNote(
                "note1", "order1", "user1", "asset1",
                OrderType.BUY, 10, 100.0, 1.0, java.time.Instant.now()
        );
        when(tradeHistoryRepository.findByUserId("user1")).thenReturn(List.of(note));

        List<ContractNote> history = tradingEngine.getTradeHistory("user1");

        assertEquals(1, history.size());
        assertEquals("note1", history.get(0).contractNoteId());
    }
}

