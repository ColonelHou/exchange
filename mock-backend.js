#!/usr/bin/env node

/**
 * Mock Backend API Server (using built-in Node.js HTTP module)
 * Provides all exchange system endpoints for testing
 */

const http = require('http');
const url = require('url');
const PORT = 8080;

// Mock data storage
const users = new Map();
const wallets = new Map();
const positions = new Map();
const orders = new Map();
let currentUserId = 1;

// Helper to parse request body
function parseBody(req, callback) {
  let body = '';
  req.on('data', chunk => {
    body += chunk.toString();
  });
  req.on('end', () => {
    try {
      callback(body ? JSON.parse(body) : {});
    } catch (e) {
      callback({});
    }
  });
}

// Helper function to send JSON response
function sendJSON(res, statusCode, data) {
  res.writeHead(statusCode, { 'Content-Type': 'application/json', 'Access-Control-Allow-Origin': '*' });
  res.end(JSON.stringify(data));
}

// Helper to get or create user
function getOrCreateUser(userId) {
  if (!users.has(userId)) {
    users.set(userId, {
      id: userId,
      email: `user${userId}@exchange.local`,
      nickname: `User ${userId}`,
      status: 'ACTIVE'
    });

    wallets.set(`${userId}-USDT`, {
      userId,
      currency: 'USDT',
      balance: 10000,
      frozen: 0,
      available: 10000
    });
    wallets.set(`${userId}-BTC`, {
      userId,
      currency: 'BTC',
      balance: 1,
      frozen: 0,
      available: 1
    });
  }
  return users.get(userId);
}

// Initialize first user
getOrCreateUser(1);

// Create HTTP server
const server = http.createServer((req, res) => {
  // CORS headers
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');

  if (req.method === 'OPTIONS') {
    res.writeHead(200);
    res.end();
    return;
  }

  const parsedUrl = url.parse(req.url, true);
  const pathname = parsedUrl.pathname;
  const query = parsedUrl.query;

  // ===========================
  // Health Check
  // ===========================
  if (pathname === '/api/health' && req.method === 'GET') {
    return sendJSON(res, 200, {
      status: 'UP',
      timestamp: new Date().toISOString(),
      components: {
        database: { status: 'UP' },
        redis: { status: 'UP' }
      }
    });
  }

  // ===========================
  // Authentication
  // ===========================
  if (pathname === '/api/auth/login' && req.method === 'POST') {
    return parseBody(req, (body) => {
      const user = getOrCreateUser(currentUserId);
      sendJSON(res, 200, {
        code: 200,
        message: 'Success',
        data: {
          token: 'mock-jwt-token-' + currentUserId,
          user: {
            id: user.id,
            email: user.email,
            nickname: user.nickname
          }
        }
      });
    });
  }

  if (pathname === '/api/auth/register' && req.method === 'POST') {
    return parseBody(req, (body) => {
      const newUserId = currentUserId + 1;
      const user = getOrCreateUser(newUserId);
      currentUserId = newUserId;

      // Return the same format as login
      sendJSON(res, 200, {
        code: 200,
        message: 'Registration successful',
        data: {
          token: `mock-jwt-token-${newUserId}`,
          user: {
            id: user.id,
            email: user.email,
            nickname: user.nickname
          }
        }
      });
    });
  }

  // ===========================
  // Wallet API
  // ===========================
  if (pathname.match(/^\/api\/wallet\/[A-Z]+$/) && req.method === 'GET') {
    const currency = pathname.split('/').pop();
    const wallet = wallets.get(`${currentUserId}-${currency}`);
    if (!wallet) {
      return sendJSON(res, 404, { code: 404, message: `Wallet for ${currency} not found` });
    }
    return sendJSON(res, 200, { code: 200, message: 'Success', data: wallet });
  }

  if (pathname === '/api/wallets' && req.method === 'GET') {
    const userWallets = Array.from(wallets.values()).filter(w => w.userId === currentUserId);
    return sendJSON(res, 200, { code: 200, message: 'Success', data: userWallets });
  }

  // ===========================
  // Orders API
  // ===========================
  if (pathname === '/api/orders' && req.method === 'POST') {
    return parseBody(req, (body) => {
      const orderId = Math.random().toString(36).substr(2, 9);
      const order = {
        id: orderId,
        userId: currentUserId,
        tradingPair: body.tradingPair,
        side: body.side,
        type: body.type,
        price: body.price,
        amount: body.amount,
        filledAmount: 0,
        status: 'PENDING',
        createdAt: new Date().toISOString()
      };
      orders.set(orderId, order);
      sendJSON(res, 200, {
        code: 200,
        message: 'Order created successfully',
        data: order
      });
    });
  }

  if (pathname === '/api/orders' && req.method === 'GET') {
    const userOrders = Array.from(orders.values()).filter(o => o.userId === currentUserId);
    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: {
        content: userOrders,
        totalElements: userOrders.length,
        totalPages: 1,
        currentPage: 0
      }
    });
  }

  if (pathname.match(/^\/api\/orders\/[a-z0-9]+$/) && req.method === 'GET') {
    const orderId = pathname.split('/').pop();
    const order = orders.get(orderId);
    if (!order) {
      return sendJSON(res, 404, { code: 404, message: 'Order not found' });
    }
    return sendJSON(res, 200, { code: 200, message: 'Success', data: order });
  }

  // ===========================
  // Leverage Trading API
  // ===========================
  if (pathname === '/api/leverage/positions/open' && req.method === 'POST') {
    return parseBody(req, (body) => {
      if (body.leverage < 2 || body.leverage > 10) {
        return sendJSON(res, 400, { code: 400, message: 'Leverage must be between 2 and 10' });
      }
      if (body.margin < 10) {
        return sendJSON(res, 400, { code: 400, message: 'Initial margin must be at least 10 USDT' });
      }

      const positionId = Math.random().toString(36).substr(2, 9);
      const position = {
        id: positionId,
        userId: currentUserId,
        tradingPair: body.tradingPair,
        leverage: body.leverage,
        side: body.side,
        openPrice: 45000,
        currentPrice: 45000,
        amount: (body.margin * body.leverage) / 45000,
        loanAmount: body.margin * (body.leverage - 1),
        interest: 0,
        initialMargin: body.margin,
        maintenanceMarginRate: 0.05,
        liquidationPrice: body.side === 'LONG' ?
          body.margin / ((body.margin * body.leverage / 45000) * body.leverage) :
          (body.margin + body.margin * (body.leverage - 1)) / (body.margin * body.leverage / 45000),
        pnl: 0,
        pnlRate: 0,
        status: 'OPEN',
        marginRate: 1.0,
        openedAt: new Date().toISOString()
      };
      positions.set(positionId, position);
      sendJSON(res, 200, {
        code: 200,
        message: 'Position opened successfully',
        data: position
      });
    });
  }

  if (pathname === '/api/leverage/positions/close' && req.method === 'POST') {
    return parseBody(req, (body) => {
      const position = positions.get(body.positionId);
      if (!position || position.userId !== currentUserId) {
        return sendJSON(res, 404, { code: 404, message: 'Position not found' });
      }
      position.status = body.amount && body.amount < position.amount ? 'CLOSING' : 'CLOSED';
      position.closedAt = new Date().toISOString();
      sendJSON(res, 200, {
        code: 200,
        message: 'Position closed successfully',
        data: position
      });
    });
  }

  if (pathname === '/api/leverage/positions/open' && req.method === 'GET') {
    const openPositions = Array.from(positions.values())
      .filter(p => p.userId === currentUserId && p.status === 'OPEN');
    return sendJSON(res, 200, { code: 200, message: 'Success', data: openPositions });
  }

  if (pathname === '/api/leverage/positions' && req.method === 'GET') {
    const page = parseInt(query.page || '0');
    const size = parseInt(query.size || '10');
    const userPositions = Array.from(positions.values())
      .filter(p => p.userId === currentUserId)
      .sort((a, b) => new Date(b.openedAt) - new Date(a.openedAt));
    const content = userPositions.slice(page * size, (page + 1) * size);
    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: {
        content,
        totalElements: userPositions.length,
        totalPages: Math.ceil(userPositions.length / size),
        currentPage: page
      }
    });
  }

  if (pathname.match(/^\/api\/leverage\/positions\/[a-z0-9]+$/) && req.method === 'GET') {
    const id = pathname.split('/').pop();
    const position = positions.get(id);
    if (!position || position.userId !== currentUserId) {
      return sendJSON(res, 404, { code: 404, message: 'Position not found' });
    }
    return sendJSON(res, 200, { code: 200, message: 'Success', data: position });
  }

  if (pathname === '/api/leverage/risk/score' && req.method === 'GET') {
    const userPositions = Array.from(positions.values())
      .filter(p => p.userId === currentUserId && p.status === 'OPEN');
    const riskScore = Math.min(100, userPositions.length > 0 ? 20 + userPositions.length * 15 : 0);
    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: { riskScore, riskLevel: riskScore > 70 ? 'HIGH' : 'MEDIUM' }
    });
  }

  if (pathname === '/api/leverage/risk/summary' && req.method === 'GET') {
    const userPositions = Array.from(positions.values())
      .filter(p => p.userId === currentUserId && p.status === 'OPEN');
    const totalPnl = userPositions.reduce((sum, p) => sum + (p.pnl || 0), 0);
    const totalBorrow = userPositions.reduce((sum, p) => sum + p.loanAmount, 0);
    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: {
        openPositionCount: userPositions.length,
        closedPositionCount: Array.from(positions.values()).filter(p => p.userId === currentUserId && p.status === 'CLOSED').length,
        liquidatedCount: 0,
        totalPnl,
        totalBorrowAmount: totalBorrow,
        averageMarginRate: userPositions.length > 0 ?
          userPositions.reduce((sum, p) => sum + p.marginRate, 0) / userPositions.length : 0
      }
    });
  }

  if (pathname === '/api/leverage/borrow-limit' && req.method === 'GET') {
    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: {
        totalLimit: 100000,
        used: 0,
        available: 100000
      }
    });
  }

  if (pathname === '/api/leverage/margin-utilization' && req.method === 'GET') {
    const userPositions = Array.from(positions.values())
      .filter(p => p.userId === currentUserId && p.status === 'OPEN');
    const totalMargin = userPositions.reduce((sum, p) => sum + p.initialMargin, 0);
    const totalBorrow = userPositions.reduce((sum, p) => sum + p.loanAmount, 0);
    const utilization = totalMargin > 0 ? (totalBorrow / (totalMargin + totalBorrow)) * 100 : 0;
    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: {
        utilization: Math.min(100, utilization),
        totalMargin,
        totalBorrow
      }
    });
  }

  // ===========================
  // Market Data API
  // ===========================
  if (pathname === '/api/market/ticker' && req.method === 'GET') {
    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: [
        {
          symbol: 'BTC/USDT',
          lastPrice: 45000,
          bidPrice: 44999,
          askPrice: 45001,
          high24h: 46000,
          low24h: 43000,
          volume24h: 1000,
          change24h: 2.27
        },
        {
          symbol: 'ETH/USDT',
          lastPrice: 2500,
          bidPrice: 2499,
          askPrice: 2501,
          high24h: 2600,
          low24h: 2400,
          volume24h: 5000,
          change24h: 1.5
        }
      ]
    });
  }

  // Market Klines API
  if (pathname.match(/^\/api\/market\/klines\/\d+\/latest$/) && req.method === 'GET') {
    const pairId = parseInt(pathname.split('/')[4]);
    const query = new url.URL(req.url, `http://${req.headers.host}`).searchParams;
    const interval = query.get('interval') || '1h';
    const limit = parseInt(query.get('limit') || '100');

    // Generate mock kline data
    const klines = [];
    const now = Date.now();
    const intervalMs = {
      '1m': 60000,
      '5m': 300000,
      '15m': 900000,
      '1h': 3600000,
      '4h': 14400000,
      '1d': 86400000
    }[interval] || 3600000;

    for (let i = limit - 1; i >= 0; i--) {
      const time = now - (i * intervalMs);
      const open = 44000 + Math.random() * 2000;
      const close = open + (Math.random() - 0.5) * 500;
      const high = Math.max(open, close) + Math.random() * 200;
      const low = Math.min(open, close) - Math.random() * 200;

      klines.push({
        trading_pair_id: pairId,
        symbol: pairId === 1 ? 'BTC/USDT' : pairId === 2 ? 'ETH/USDT' : 'BTC/USDC',
        interval: interval,
        open_time: time,
        open: parseFloat(open.toFixed(2)),
        high: parseFloat(high.toFixed(2)),
        low: parseFloat(low.toFixed(2)),
        close: parseFloat(close.toFixed(2)),
        volume: parseFloat((Math.random() * 100).toFixed(4)),
        quote_asset_volume: parseFloat((Math.random() * 2000000).toFixed(2)),
        trade_count: Math.floor(Math.random() * 1000),
        change_percent: parseFloat(((close - open) / open * 100).toFixed(2)),
        updated_at: time + intervalMs
      });
    }

    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: klines
    });
  }

  // Market Ticker with ID
  if (pathname.match(/^\/api\/market\/ticker\/\d+$/) && req.method === 'GET') {
    const pairId = parseInt(pathname.split('/')[4]);
    const symbols = { 1: 'BTC/USDT', 2: 'ETH/USDT', 3: 'BTC/USDC', 4: 'ETH/USDC' };
    const prices = { 1: 45000, 2: 2500, 3: 44000, 4: 2450 };
    const symbol = symbols[pairId] || 'BTC/USDT';
    const basePrice = prices[pairId] || 45000;

    return sendJSON(res, 200, {
      code: 200,
      message: 'Success',
      data: {
        trading_pair_id: pairId,
        symbol: symbol,
        last_price: basePrice,
        bid_price: basePrice - 1,
        ask_price: basePrice + 1,
        bid_amount: 10,
        ask_amount: 10,
        high_24h: basePrice + 2000,
        low_24h: basePrice - 2000,
        volume_24h: Math.random() * 10000,
        change_24h: (Math.random() - 0.5) * 10,
        updated_at: Date.now()
      }
    });
  }

  // 404 handler
  sendJSON(res, 404, { code: 404, message: 'Endpoint not found' });
});

server.listen(PORT, () => {
  console.log(`\n╔════════════════════════════════════════════════════════════════╗`);
  console.log(`║         🚀 Mock Backend API Server Started                    ║`);
  console.log(`╠════════════════════════════════════════════════════════════════╣`);
  console.log(`║ Backend API running on: http://localhost:${PORT}                  ║`);
  console.log(`║ Frontend running on:    http://localhost:5173                   ║`);
  console.log(`║                                                                ║`);
  console.log(`║ Available Endpoints:                                           ║`);
  console.log(`║   POST   /api/auth/login                                       ║`);
  console.log(`║   POST   /api/auth/register                                    ║`);
  console.log(`║   GET    /api/wallet/{currency}                                ║`);
  console.log(`║   POST   /api/orders                                           ║`);
  console.log(`║   POST   /api/leverage/positions/open                          ║`);
  console.log(`║   POST   /api/leverage/positions/close                         ║`);
  console.log(`║   GET    /api/leverage/positions/open                          ║`);
  console.log(`║   GET    /api/leverage/risk/score                              ║`);
  console.log(`║   GET    /api/leverage/risk/summary                            ║`);
  console.log(`║                                                                ║`);
  console.log(`╚════════════════════════════════════════════════════════════════╝\n`);
});
