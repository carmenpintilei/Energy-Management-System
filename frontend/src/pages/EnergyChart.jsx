// EnergyChart.jsx
import React from 'react';
import { Bar } from 'react-chartjs-2';
// Importă elementele necesare de la Chart.js
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend } from 'chart.js';

// Înregistrează componentele necesare
ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

function EnergyChart({ data }) {
    // Transformă datele brute (timestamp, energyConsumption) în formatul cerut de Chart.js
    const chartData = {
        labels: data.map(item => new Date(item.timestamp).getHours() + ':00'), // Ora pe Axa X
        datasets: [
            {
                label: 'Consum Orar (kWh)',
                data: data.map(item => item.energyConsumption), // Valoarea pe Axa Y
                backgroundColor: 'rgba(162, 33, 175, 0.7)', // #a21caf
                borderColor: '#a21caf',
                borderWidth: 1,
            },
        ],
    };

    const options = {
        responsive: true,
        plugins: {
            legend: {
                position: 'top',
            },
            title: {
                display: true,
                text: 'Consumul de Energie pe 24 de Ore',
            },
        },
        scales: {
            y: {
                beginAtZero: true,
                title: {
                    display: true,
                    text: 'Consum (kWh)'
                }
            }
        }
    };

    return <Bar data={chartData} options={options} />;
}

export default EnergyChart;