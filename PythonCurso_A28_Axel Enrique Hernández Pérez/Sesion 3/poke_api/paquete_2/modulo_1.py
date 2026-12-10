"""Módulo 1 del paquete 2: manejo de colores con colorama.

Autor: Axel Hernandez
"""

import colorama

colorama.init(autoreset=True)

COLOR_DICT: dict[str, str] = {
    "red": colorama.Fore.RED,
    "green": colorama.Fore.GREEN,
    "yellow": colorama.Fore.YELLOW,
    "blue": colorama.Fore.BLUE,
    "magenta": colorama.Fore.MAGENTA,
    "cyan": colorama.Fore.CYAN,
    "white": colorama.Fore.WHITE,
}


def imprimir_color(texto: str, color: str = "white") -> None:
    """Imprime un texto en consola usando el color indicado."""
    prefijo = COLOR_DICT.get(color.lower(), colorama.Fore.WHITE)
    print(f"{prefijo}{texto}{colorama.Style.RESET_ALL}")
