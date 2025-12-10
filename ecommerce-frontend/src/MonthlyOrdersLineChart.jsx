// MonthlyOrdersLineChart.jsx
import React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, Area, AreaChart } from 'recharts';

const MonthlyOrdersLineChart = ({ data }) => {
  return (
    <ResponsiveContainer width="100%" height={300}>
      <AreaChart data={data}>
        <defs>
          <linearGradient id="colorOrders" x1="0" y1="0" x2="0" y2="1">
            <stop offset="5%" stopColor="#f97316" stopOpacity={0.8}/>
            <stop offset="95%" stopColor="#f97316" stopOpacity={0}/>
          </linearGradient>
        </defs>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis 
          dataKey="month"
          style={{ fontSize: '12px' }}
        />
        <YAxis allowDecimals={false} />
        <Tooltip 
          formatter={(value) => [`${value} đơn`, 'Số đơn hàng']}
        />
        <Legend />
        <Area 
          type="monotone" 
          dataKey="orders" 
          stroke="#f97316" 
          fillOpacity={1} 
          fill="url(#colorOrders)"
          name="Số đơn hàng"
        />
      </AreaChart>
    </ResponsiveContainer>
  );
};

export default MonthlyOrdersLineChart;