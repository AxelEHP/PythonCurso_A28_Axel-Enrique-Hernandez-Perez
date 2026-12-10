"""Sesión 2: generadores con yield y consumo bajo demanda.

Autor: Axel Hernandez
"""

from collections.abc import Generator


def folios_lista() -> list[int]:
    """Retorna todos los folios en memoria dentro de una lista."""
    return [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]


def folios_generador() -> Generator[int, None, None]:
    """Genera folios del 1 al 10 uno a la vez usando yield."""
    for folio in range(1, 11):
        yield folio


def main() -> None:
    """Compara el acceso por lista frente al generador con next()."""
    print(folios_lista()[5])

    pedidos = folios_generador()
    print(next(pedidos))
    print(next(pedidos))
    print(next(pedidos))
    print(next(pedidos))
    print(next(pedidos))
    print(list(pedidos))


if __name__ == "__main__":
    main()
