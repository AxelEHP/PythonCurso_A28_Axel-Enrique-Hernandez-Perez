"""Sesión 2: valores por defecto, *args y **kwargs.

Autor: Axel Hernandez
"""


def saludar(nombre: str = "Invitado") -> str:
    """Retorna un saludo formal usando un valor predeterminado."""
    return f"Hola, {nombre}. Bienvenido"


# Orden incorrecto (genera SyntaxError porque un parámetro obligatorio sigue a
# parámetros con valor por defecto):
# def resta(num1: int = 1, num2: int = 0, num3: int):
#     print(num1 - num2 - num3)


def resta(num3: int, num1: int = 1, num2: int = 0) -> int:
    """Ejemplo corregido colocando el parámetro obligatorio al inicio."""
    return num1 - num2 - num3


def sumas(num1: int, num2: int = 0, num3: int = 5) -> int:
    """Suma un parámetro obligatorio y dos opcionales."""
    return num1 + num2 + num3


def sumar(*args: int) -> int:
    """Recibe una cantidad variable de argumentos posicionales."""
    print(args)
    print(type(args))
    return sum(args)


def mostrar_informacion(**kwargs: object) -> None:
    """Recibe una cantidad variable de argumentos por nombre."""
    print(type(kwargs))
    for clave, valor in kwargs.items():
        print(f"{clave}: {valor}")


def registrar_usuario(
    nombre: str,
    edad: int,
    *args: str,
    **kwargs: object,
) -> None:
    """Combina parámetros posicionales, *args y **kwargs."""
    print(f"Nombre: {nombre}")
    print(f"Edad: {edad}")

    for dato in args:
        print(dato)

    for clave, valor in kwargs.items():
        print(f"{clave}: {valor}")


def main() -> None:
    """Ejecuta todos los ejemplos de funciones avanzadas."""
    print(saludar())
    print(saludar("Axel Hernandez"))

    print("Resta válida:", resta(4))
    print(sumas(3))
    print(sumas(3, 4))
    print(sumas(3, 4, 10))
    print(sumas(num1=3, num2=5, num3=8))

    print(f"El resultado es: {sumar(10, 20, 30, 40)}")

    mostrar_informacion(nombre="Axel Hernandez", edad=25, ciudad="México")

    registrar_usuario(
        "Axel Hernandez",
        25,
        "Desarrollador",
        "Python",
        ciudad="Mexico",
        activo=True,
    )


if __name__ == "__main__":
    main()
