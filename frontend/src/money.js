export const money = (value) => `₹${Number(value).toFixed(2)}`

export const signedMoney = (value) => {
  const amount = Number(value)
  if (amount === 0) return money(0)
  return `${amount > 0 ? '+' : '-'}${money(Math.abs(amount))}`
}
