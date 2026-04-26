#!/usr/bin/env python3
"""
Gera graficos comparativos das tres variantes de DSU (Naive, Rank, Tarjan)
a partir dos CSVs produzidos pelo benchmark Java.
"""

import pandas as pd
import matplotlib.pyplot as plt
import matplotlib.ticker as ticker
import os

RESULTS_DIR = os.path.join(os.path.dirname(__file__), '..', 'tp1-fpaa', 'results')
OUTPUT_DIR = os.path.join(os.path.dirname(__file__), '..', 'graficos')

CORES = {'naive': '#e74c3c', 'rank': '#2ecc71', 'tarjan': '#3498db'}
LABELS = {'naive': 'Naive', 'rank': 'Union by Rank', 'tarjan': 'Tarjan (Rank + Path Compression)'}
MARKERS = {'naive': 'o', 'rank': 's', 'tarjan': '^'}


def carregar(cenario):
    caminho = os.path.join(RESULTS_DIR, f'cenario_{cenario}.csv')
    return pd.read_csv(caminho)


def salvar(fig, nome):
    os.makedirs(OUTPUT_DIR, exist_ok=True)
    caminho = os.path.join(OUTPUT_DIR, nome)
    fig.savefig(caminho, dpi=200, bbox_inches='tight')
    print(f'  -> {caminho}')
    plt.close(fig)


def plot_tempo_vs_n(df):
    """Grafico 1: Tempo (ms) vs n — cenario A, escala log-log."""
    fig, ax = plt.subplots(figsize=(9, 6))
    for var in ['naive', 'rank', 'tarjan']:
        dados = df[df['variante'] == var].sort_values('n')
        ax.plot(dados['n'], dados['tempo_ms'],
                marker=MARKERS[var], color=CORES[var], label=LABELS[var], linewidth=2)
    ax.set_xscale('log')
    ax.set_yscale('log')
    ax.set_xlabel('Numero de vertices (n)')
    ax.set_ylabel('Tempo (ms)')
    ax.set_title('Tempo de execucao vs tamanho do grafo (Cenario A — esparso, m = 5n)')
    ax.legend()
    ax.grid(True, which='both', linestyle='--', alpha=0.5)
    salvar(fig, '1_tempo_vs_n.png')


def plot_operacoes_vs_n(df):
    """Grafico 2: Total de operacoes vs n — cenario A, escala log-log."""
    fig, ax = plt.subplots(figsize=(9, 6))
    for var in ['naive', 'rank', 'tarjan']:
        dados = df[df['variante'] == var].sort_values('n')
        ax.plot(dados['n'], dados['total_ops'],
                marker=MARKERS[var], color=CORES[var], label=LABELS[var], linewidth=2)
    ax.set_xscale('log')
    ax.set_yscale('log')
    ax.set_xlabel('Numero de vertices (n)')
    ax.set_ylabel('Total de operacoes (reads + writes)')
    ax.set_title('Operacoes no array parent[] vs tamanho do grafo (Cenario A)')
    ax.legend()
    ax.grid(True, which='both', linestyle='--', alpha=0.5)
    salvar(fig, '2_operacoes_vs_n.png')


def plot_tempo_vs_m(df):
    """Grafico 3: Tempo vs m com n fixo — cenario B."""
    fig, ax = plt.subplots(figsize=(9, 6))
    for var in ['naive', 'rank', 'tarjan']:
        dados = df[df['variante'] == var].sort_values('m')
        ax.plot(dados['m'], dados['tempo_ms'],
                marker=MARKERS[var], color=CORES[var], label=LABELS[var], linewidth=2)
    ax.set_xlabel('Numero de arestas (m)')
    ax.set_ylabel('Tempo (ms)')
    ax.set_title('Tempo de execucao vs numero de arestas (Cenario B — n = 10.000 fixo)')
    ax.legend()
    ax.grid(True, linestyle='--', alpha=0.5)
    ax.xaxis.set_major_formatter(ticker.FuncFormatter(lambda x, _: f'{x/1000:.0f}k'))
    salvar(fig, '3_tempo_vs_m.png')


def plot_adversarial(df):
    """Grafico 4: Cenario adversarial (cadeia linear) — tempo e operacoes."""
    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 6))

    for var in ['naive', 'rank', 'tarjan']:
        dados = df[df['variante'] == var].sort_values('n')
        ax1.plot(dados['n'], dados['tempo_ms'],
                 marker=MARKERS[var], color=CORES[var], label=LABELS[var], linewidth=2)
        ax2.plot(dados['n'], dados['total_ops'],
                 marker=MARKERS[var], color=CORES[var], label=LABELS[var], linewidth=2)

    ax1.set_xscale('log')
    ax1.set_yscale('log')
    ax1.set_xlabel('Numero de vertices (n)')
    ax1.set_ylabel('Tempo (ms)')
    ax1.set_title('Tempo — Cenario C (adversarial)')
    ax1.legend()
    ax1.grid(True, which='both', linestyle='--', alpha=0.5)

    ax2.set_xscale('log')
    ax2.set_yscale('log')
    ax2.set_xlabel('Numero de vertices (n)')
    ax2.set_ylabel('Total de operacoes')
    ax2.set_title('Operacoes — Cenario C (adversarial)')
    ax2.legend()
    ax2.grid(True, which='both', linestyle='--', alpha=0.5)

    fig.suptitle('Cenario adversarial — cadeia linear (m = n - 1)', fontsize=13, y=1.02)
    salvar(fig, '4_adversarial.png')


def plot_speedup(df):
    """Grafico 5: Speedup relativo (Naive/Rank e Naive/Tarjan) — cenario A."""
    naive = df[df['variante'] == 'naive'].set_index('n')
    rank = df[df['variante'] == 'rank'].set_index('n')
    tarjan = df[df['variante'] == 'tarjan'].set_index('n')

    # Somente os n onde todas as tres variantes foram executadas
    ns_comuns = naive.index.intersection(rank.index).intersection(tarjan.index).sort_values()

    speedup_rank = naive.loc[ns_comuns, 'tempo_ms'].values / rank.loc[ns_comuns, 'tempo_ms'].values
    speedup_tarjan = naive.loc[ns_comuns, 'tempo_ms'].values / tarjan.loc[ns_comuns, 'tempo_ms'].values

    fig, ax = plt.subplots(figsize=(9, 6))
    ax.plot(ns_comuns, speedup_rank,
            marker='s', color=CORES['rank'], label='Speedup Rank vs Naive', linewidth=2)
    ax.plot(ns_comuns, speedup_tarjan,
            marker='^', color=CORES['tarjan'], label='Speedup Tarjan vs Naive', linewidth=2)
    ax.axhline(y=1, color='gray', linestyle='--', alpha=0.5)

    ax.set_xscale('log')
    ax.set_xlabel('Numero de vertices (n)')
    ax.set_ylabel('Speedup (x vezes mais rapido)')
    ax.set_title('Speedup relativo ao Naive (Cenario A — esparso)')
    ax.legend()
    ax.grid(True, which='both', linestyle='--', alpha=0.5)
    salvar(fig, '5_speedup.png')


def main():
    print('Gerando graficos...\n')

    df_a = carregar('a')
    df_b = carregar('b')
    df_c = carregar('c')

    print('[1/5] Tempo vs n (Cenario A)')
    plot_tempo_vs_n(df_a)

    print('[2/5] Operacoes vs n (Cenario A)')
    plot_operacoes_vs_n(df_a)

    print('[3/5] Tempo vs m (Cenario B)')
    plot_tempo_vs_m(df_b)

    print('[4/5] Adversarial (Cenario C)')
    plot_adversarial(df_c)

    print('[5/5] Speedup relativo (Cenario A)')
    plot_speedup(df_a)

    print(f'\nTodos os graficos salvos em: {os.path.abspath(OUTPUT_DIR)}')


if __name__ == '__main__':
    main()
