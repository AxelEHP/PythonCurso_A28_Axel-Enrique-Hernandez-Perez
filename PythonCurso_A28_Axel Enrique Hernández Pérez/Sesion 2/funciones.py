"""Sesión 2: definición de funciones, parámetros, return y docstrings.

Autor: Axel Hernandez
"""


def saludar(nombre: str) -> str:
    """Retorna un saludo formal."""
    return f"Hola, {nombre}. Bienvenido"


def funcion_uno() -> None:
    """Función sin parámetros y sin valor de retorno."""
    print("Hola")


def funcion_dos(nombre: str) -> None:
    """Función con parámetro obligatorio y sin valor de retorno."""
    print(f"Hola {nombre}")


def funcion_tres() -> str:
    """Función sin parámetros y con valor de retorno."""
    return "Hola mundo!"


def funcion_cuatro(num1: int, num2: int) -> str:
    """Realiza la suma de dos números y devuelve el resultado como texto.

    Args:
        num1 (int): Primer número que se utilizará en la operación.
        num2 (int): Segundo número que se utilizará en la operación.

    Returns:
        str: Texto que contiene el resultado de la suma.
    """
    return f"La suma es: {num1 + num2}"


def main() -> None:
    """Ejecuta todos los ejemplos de funciones de la sesión."""
    print(saludar("Axel Hernandez"))
    print(saludar("Alan"))
    print(saludar("Manuel"))

    funcion_uno()

    funcion_dos("Axel")
    try:
        funcion_dos()  # type: ignore[call-arg]
    except TypeError as error:
        print("Error esperado al omitir parámetro obligatorio:", error)

    valor = funcion_tres()
    print(valor)

    suma = funcion_cuatro(3, 5)
    print(suma)
    print("Docstring de funcion_cuatro:")
    print(funcion_cuatro.__doc__)


if __name__ == "__main__":
    main()
