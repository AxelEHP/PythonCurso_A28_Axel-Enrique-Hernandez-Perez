"""Sesión 2: decoradores, *args/**kwargs, functools.wraps y medición.

Autor: Axel Hernandez
"""

from functools import wraps
from time import perf_counter


def mi_decorador_simple(funcion):
    """Decorador básico sin argumentos."""

    def funcion_modificada():
        print("Antes de ejecutar la función")
        funcion()
        print("Después de ejecutar la función")

    return funcion_modificada


def mi_decorador_flexible(funcion):
    """Decorador que acepta *args y **kwargs."""

    def funcion_modificada(*args, **kwargs):
        print("Antes de ejecutar la función")
        resultado = funcion(*args, **kwargs)
        print(f"Realizando proceso... {resultado}")
        print("Después de ejecutar la función")
        return resultado

    return funcion_modificada


def decorador_sin_wraps(funcion):
    """Decorador sin @wraps: oculta el nombre y docstring originales."""

    def funcion_modificada(*args, **kwargs):
        return funcion(*args, **kwargs)

    return funcion_modificada


def medir_tiempo(funcion):
    """Decorador con @wraps que mide el tiempo de ejecución en segundos."""

    @wraps(funcion)
    def funcion_modificada(*args, **kwargs):
        inicio = perf_counter()
        resultado = funcion(*args, **kwargs)
        tiempo = perf_counter() - inicio
        print(f"Tiempo de ejecución ({funcion.__name__}): {tiempo:.6f} s")
        return resultado

    return funcion_modificada


def saludar_manual() -> None:
    """Saludo simple para envolver manualmente."""
    print("Hola, mundo!")


@mi_decorador_simple
def saludar_decorado() -> None:
    """Saludo decorado con @."""
    print("Hola, mundo!")


@mi_decorador_flexible
def sumar(num1: int, num2: int) -> int:
    """Suma dos enteros."""
    return num1 + num2


@mi_decorador_flexible
def saludar_persona(nombre: str) -> str:
    """Saluda a una persona por su nombre."""
    return f"Hola, {nombre}!"


@decorador_sin_wraps
def calcular_precio_sin_wraps(precio: int) -> float:
    """Calcula el precio de un producto más el IVA."""
    return precio * 1.16


@medir_tiempo
def calcular_precio_con_wraps(precio: int) -> float:
    """Calcula el precio de un producto más el IVA."""
    return precio * 1.16


@medir_tiempo
def procesar_registros_menos() -> int:
    """Suma los primeros 99 enteros positivos."""
    total = 0
    for numero in range(1, 100):
        total += numero
    return total


@medir_tiempo
def procesar_registros_mas() -> int:
    """Suma del 0 al 999,999."""
    total = 0
    for numero in range(1_000_000):
        total += numero
    return total


def main() -> None:
    """Ejecuta todos los ejemplos de decoradores."""
    saludo = mi_decorador_simple(saludar_manual)
    saludo()
    saludar_decorado()

    print(f"{sumar(10, 20)}\n")
    print(f"{saludar_persona('Axel Hernandez')}")

    print(
        "\nSin @wraps -> nombre:",
        calcular_precio_sin_wraps.__name__,
        "| doc:",
        calcular_precio_sin_wraps.__doc__,
    )
    print(
        "Con @wraps -> nombre:",
        calcular_precio_con_wraps.__name__,
        "| doc:",
        calcular_precio_con_wraps.__doc__,
    )

    resultado1 = procesar_registros_menos()
    resultado2 = procesar_registros_mas()
    print(f"\nResultado 1: {resultado1}")
    print(f"Resultado 2: {resultado2}")


if __name__ == "__main__":
    main()
