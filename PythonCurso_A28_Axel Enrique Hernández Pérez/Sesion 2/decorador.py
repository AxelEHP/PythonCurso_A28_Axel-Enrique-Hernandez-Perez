"""Ejercicio Sesión 2: decorador personalizado para medir tiempo.

Autor: Axel Hernandez
"""

from datetime import datetime
from functools import wraps
from time import perf_counter


def medir_tiempo(func):
    """Registra la ejecución de una función y mide su tiempo en segundos."""

    @wraps(func)
    def wrapper(*args, **kwargs):
        print(
            f"[{datetime.now():%d/%m/%Y %H:%M}] "
            f"antes de ejecutar '{func.__name__}'"
        )
        inicio = perf_counter()
        resultado = func(*args, **kwargs)
        duracion = perf_counter() - inicio
        print(
            f"[{datetime.now():%d/%m/%Y %H:%M}] "
            f"después de ejecutar '{func.__name__}' "
            f"(duración: {duracion:.6f} s)"
        )
        return resultado

    return wrapper


@medir_tiempo
def sumar(a: float, b: float) -> float:
    """Retorna la suma de dos números."""
    return a + b


@medir_tiempo
def procesar_lote(cantidad: int = 100_000) -> int:
    """Suma los enteros de 0 hasta cantidad - 1 para medir rendimiento."""
    return sum(range(cantidad))


if __name__ == "__main__":
    print("Resultado suma:", sumar(3, 5))
    print("Resultado lote:", procesar_lote())
