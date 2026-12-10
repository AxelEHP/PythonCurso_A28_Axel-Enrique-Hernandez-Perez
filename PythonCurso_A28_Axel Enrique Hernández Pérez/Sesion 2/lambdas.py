"""Sesión 2: lambdas, map, filter, sorted, min, max y orden superior.

Autor: Axel Hernandez
"""


def sumar_tradicional(numero1: float, numero2: float) -> float:
    """Suma dos números con una función tradicional."""
    return numero1 + numero2


def aplicar_iva(precio: float) -> float:
    """Aplica 16% de IVA a un precio."""
    return precio * 1.16


def filtro_mayor_a_500(precio: float) -> bool:
    """Indica si el precio supera 500."""
    return precio > 500


def ejecutar_operacion(funcion, numero: float) -> float:
    """Función de orden superior que aplica una función a un número."""
    return funcion(numero)


def main() -> None:
    """Ejecuta los ejemplos de lambdas, map, filter y ordenamiento."""
    print(sumar_tradicional(10, 20))

    sumar_lambda = lambda numero1, numero2: numero1 + numero2  # noqa: E731
    print(sumar_lambda(10, 20))

    # Map
    precios = [100, 250, 500, 750, 1000]
    print(list(map(aplicar_iva, precios)))

    precios_con_iva = map(lambda precio: precio * 1.16, precios)
    print(precios_con_iva)
    print(list(precios_con_iva))

    # Filter
    precios_extendidos = [100, 250, 500, 750, 1000, 1500]
    print(list(filter(filtro_mayor_a_500, precios_extendidos)))
    print(list(filter(lambda precio: precio > 500, precios_extendidos)))

    # Sorted, min y max con key=lambda
    productos = [
        {"nombre": "Teclado", "precio": 500},
        {"nombre": "Mouse", "precio": 250},
        {"nombre": "Monitor", "precio": 3000},
        {"nombre": "Audifonos", "precio": 750},
    ]

    productos_ordenados = sorted(
        productos,
        key=lambda producto: producto["nombre"],
    )
    for producto in productos_ordenados:
        print(producto)

    economico = min(productos, key=lambda producto: producto["precio"])
    print(f"Mas economico: {economico}")

    costoso = max(productos, key=lambda producto: producto["precio"])
    print(f"Mas caro: {costoso}")

    # Función de orden superior
    print(f"Multi: {ejecutar_operacion(lambda x: x * 2, 10)}")
    print(f"Div: {ejecutar_operacion(lambda x: x / 2, 10)}")
    print(f"Sum: {ejecutar_operacion(lambda x: x + 2, 10)}")
    print(f"Res: {ejecutar_operacion(lambda x: x - 2, 10)}")


if __name__ == "__main__":
    main()
