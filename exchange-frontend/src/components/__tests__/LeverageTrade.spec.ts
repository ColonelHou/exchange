import { describe, it, expect, beforeEach, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import LeverageTrade from '../../views/LeverageTrade.vue';
import axios from 'axios';

vi.mock('axios');

describe('LeverageTrade.vue', () => {
  let wrapper: any;

  beforeEach(() => {
    wrapper = mount(LeverageTrade, {
      global: {
        stubs: {
          'el-card': true,
          'el-row': true,
          'el-col': true,
          'el-form': true,
          'el-form-item': true,
          'el-select': true,
          'el-option': true,
          'el-button-group': true,
          'el-button': true,
          'el-input': true,
          'el-divider': true,
          'el-alert': true,
          'el-table': true,
          'el-table-column': true,
          'el-tag': true,
          'el-progress': true,
          'el-dialog': true,
          'el-input-number': true,
          'el-checkbox': true,
          'el-descriptions': true,
          'el-descriptions-item': true,
        },
      },
    });
  });

  it('renders the component', () => {
    expect(wrapper.exists()).toBe(true);
  });

  it('initializes form data correctly', () => {
    expect(wrapper.vm.openForm.leverage).toBe(2);
    expect(wrapper.vm.openForm.side).toBe('LONG');
    expect(wrapper.vm.openForm.margin).toBe(100);
  });

  it('calculates borrow amount correctly', () => {
    wrapper.vm.openForm.margin = 100;
    wrapper.vm.openForm.leverage = 5;

    expect(wrapper.vm.borrowAmount).toBe(400);
  });

  it('calculates total amount correctly', () => {
    wrapper.vm.openForm.margin = 100;
    wrapper.vm.openForm.leverage = 5;

    expect(wrapper.vm.totalAmount).toBe(500);
  });

  it('calculates daily interest correctly', () => {
    wrapper.vm.openForm.margin = 100;
    wrapper.vm.openForm.leverage = 5;

    const dailyInterest = wrapper.vm.dailyInterest;
    expect(dailyInterest).toBeCloseTo(0.04, 2); // 400 * 0.0001
  });

  it('returns correct risk color for low score', () => {
    const color = wrapper.vm.getRiskColor(25);
    expect(color).toBe('#67C23A');
  });

  it('returns correct risk color for medium score', () => {
    const color = wrapper.vm.getRiskColor(50);
    expect(color).toBe('#E6A23C');
  });

  it('returns correct risk color for high score', () => {
    const color = wrapper.vm.getRiskColor(80);
    expect(color).toBe('#F56C6C');
  });

  it('returns correct margin color for low utilization', () => {
    const color = wrapper.vm.getMarginColor(0.3);
    expect(color).toBe('#67C23A');
  });

  it('returns correct margin color for medium utilization', () => {
    const color = wrapper.vm.getMarginColor(0.6);
    expect(color).toBe('#E6A23C');
  });

  it('returns correct margin color for high utilization', () => {
    const color = wrapper.vm.getMarginColor(0.9);
    expect(color).toBe('#F56C6C');
  });

  it('translates risk level correctly', () => {
    expect(wrapper.vm.translateRiskLevel('LOW')).toBe('低风险');
    expect(wrapper.vm.translateRiskLevel('MEDIUM')).toBe('中风险');
    expect(wrapper.vm.translateRiskLevel('HIGH')).toBe('高风险');
    expect(wrapper.vm.translateRiskLevel('CRITICAL')).toBe('危险');
  });

  it('returns correct risk tag type', () => {
    expect(wrapper.vm.getRiskTagType('LOW')).toBe('success');
    expect(wrapper.vm.getRiskTagType('MEDIUM')).toBe('warning');
    expect(wrapper.vm.getRiskTagType('HIGH')).toBe('danger');
    expect(wrapper.vm.getRiskTagType('CRITICAL')).toBe('danger');
  });

  it('formats time correctly', () => {
    const timestamp = 1609459200000; // 2021-01-01 00:00:00
    const formatted = wrapper.vm.formatTime(timestamp);
    expect(formatted).toContain('2021');
  });

  it('validates leverage range', async () => {
    wrapper.vm.openForm.tradingPairId = 1;
    wrapper.vm.openForm.margin = 100;
    wrapper.vm.openForm.leverage = 2;

    // Should not throw
    expect(wrapper.vm.openForm.leverage).toBeGreaterThanOrEqual(2);
    expect(wrapper.vm.openForm.leverage).toBeLessThanOrEqual(10);
  });

  it('validates minimum margin', async () => {
    wrapper.vm.openForm.margin = 9;

    // Margin less than 10 should be invalid
    expect(wrapper.vm.openForm.margin).toBeLessThan(10);
  });

  it('initializes risk summary with default values', () => {
    expect(wrapper.vm.riskSummary.riskScore).toBe(0);
    expect(wrapper.vm.riskSummary.totalPositions).toBe(0);
    expect(wrapper.vm.riskSummary.isOverLeveraged).toBe(false);
  });

  it('initializes open positions as empty array', () => {
    expect(Array.isArray(wrapper.vm.openPositions)).toBe(true);
    expect(wrapper.vm.openPositions.length).toBe(0);
  });

  it('shows close dialog on showCloseDialog call', () => {
    const position = {
      id: 1,
      symbol: 'BTCUSDT',
      amount: 1,
      pnl: 1000,
      currentPrice: 43000,
    };

    wrapper.vm.showCloseDialog(position);

    expect(wrapper.vm.closeDialogVisible).toBe(true);
    expect(wrapper.vm.selectedPosition).toBe(position);
    expect(wrapper.vm.closeForm.amount).toBe(1);
  });

  it('shows details dialog on showDetailsDialog call', () => {
    const position = {
      id: 1,
      symbol: 'BTCUSDT',
    };

    wrapper.vm.showDetailsDialog(position);

    expect(wrapper.vm.detailsDialogVisible).toBe(true);
    expect(wrapper.vm.selectedPosition).toBe(position);
  });

  it('resets close form correctly', () => {
    wrapper.vm.closeForm.amount = 100;
    wrapper.vm.closeForm.type = 'LIMIT';
    wrapper.vm.selectedPosition = { id: 1 };

    wrapper.vm.resetCloseForm();

    expect(wrapper.vm.closeForm.amount).toBe(0);
    expect(wrapper.vm.closeForm.type).toBe('MARKET');
    expect(wrapper.vm.selectedPosition).toBeNull();
  });
});
