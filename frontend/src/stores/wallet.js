import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useWalletStore = defineStore('wallet', () => {
  // 账户余额
  const balance = ref(1280.50)
  
  // 本月收入
  const monthIncome = ref(3580.00)
  
  // 本月支出
  const monthExpense = ref(680.00)
  
  // 待结算
  const pendingAmount = ref(120.00)
  
  // 交易记录
  const transactions = ref([
    { type: 'income', title: '车位出租收入', time: '2024-12-30 14:30', amount: 25.00 },
    { type: 'expense', title: '车位预约支付', time: '2024-12-30 10:15', amount: 15.00 },
    { type: 'income', title: '车位出租收入', time: '2024-12-29 18:45', amount: 30.00 },
    { type: 'expense', title: '车位预约支付', time: '2024-12-29 09:20', amount: 20.00 },
    { type: 'income', title: '账户充值', time: '2024-12-28 16:00', amount: 100.00 },
  ])
  
  // 格式化余额显示
  const formattedBalance = computed(() => {
    return balance.value.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
  })
  
  // 充值
  const recharge = (amount) => {
    balance.value += amount
    transactions.value.unshift({
      type: 'income',
      title: '账户充值',
      time: new Date().toLocaleString('zh-CN'),
      amount: amount
    })
    monthIncome.value += amount
  }
  
  // 支付（扣款）
  const pay = (amount, description = '车位预约支付') => {
    if (balance.value >= amount) {
      balance.value -= amount
      transactions.value.unshift({
        type: 'expense',
        title: description,
        time: new Date().toLocaleString('zh-CN'),
        amount: amount
      })
      monthExpense.value += amount
      return true
    }
    return false
  }
  
  // 收入（车位出租收入）
  const addIncome = (amount, description = '车位出租收入') => {
    balance.value += amount
    transactions.value.unshift({
      type: 'income',
      title: description,
      time: new Date().toLocaleString('zh-CN'),
      amount: amount
    })
    monthIncome.value += amount
  }
  
  // 提现
  const withdraw = (amount) => {
    if (balance.value >= amount) {
      balance.value -= amount
      transactions.value.unshift({
        type: 'expense',
        title: '提现到银行卡',
        time: new Date().toLocaleString('zh-CN'),
        amount: amount
      })
      return true
    }
    return false
  }
  
  return {
    balance,
    monthIncome,
    monthExpense,
    pendingAmount,
    transactions,
    formattedBalance,
    recharge,
    pay,
    addIncome,
    withdraw
  }
})
