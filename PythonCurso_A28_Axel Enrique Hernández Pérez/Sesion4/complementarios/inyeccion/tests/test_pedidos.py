"""Pruebas unitarias con dependency_injector y override (Sesión 4).

Autor: Axel Hernandez
"""

from pathlib import Path
import sys

from dependency_injector import providers
import pytest

if __name__ == "__main__":
    sys.path.insert(0, str(Path(__file__).resolve().parents[4]))

from Sesion4.complementarios.inyeccion.src.pedidos import (  # noqa: E402
    Contenedor,
    FakeRepo,
)


@pytest.fixture
def contenedor() -> Contenedor:
    """Provee un contenedor nuevo para cada prueba."""
    return Contenedor()


@pytest.fixture
def fake_repo() -> FakeRepo:
    """Provee un repositorio falso limpio para cada prueba."""
    return FakeRepo()


def test_repo_override_con_fake(
    contenedor: Contenedor,
    fake_repo: FakeRepo,
) -> None:
    """Verifica que override sustituya el repositorio real por FakeRepo."""
    with contenedor.repo.override(providers.Object(fake_repo)):
        contenedor.repo().guardar({"total": 9000, "cliente": "Axel Hernandez"})

    assert fake_repo.pedidos == [{"total": 9000, "cliente": "Axel Hernandez"}]


def test_servicio_pedidos_usa_fake_repo(
    contenedor: Contenedor,
    fake_repo: FakeRepo,
) -> None:
    """Verifica que ServicioPedidos reciba la dependencia sobreescrita."""
    with contenedor.repo.override(providers.Object(fake_repo)):
        servicio = contenedor.servicio_pedidos()
        pedido = servicio.registrar_pedido(9000)

    assert pedido == {"total": 9000}
    assert fake_repo.pedidos == [{"total": 9000}]


def test_servicio_pedidos_con_cliente_y_acumulado(
    contenedor: Contenedor,
    fake_repo: FakeRepo,
) -> None:
    """Verifica el registro con cliente, el acumulado y limpieza de FakeRepo."""
    with contenedor.repo.override(providers.Object(fake_repo)):
        servicio = contenedor.servicio_pedidos()
        p1 = servicio.registrar_pedido(1500, cliente="Axel Hernandez")
        p2 = servicio.registrar_pedido(2500, cliente="Axel Hernandez")

    assert p1 == {"total": 1500, "cliente": "Axel Hernandez"}
    assert p2 == {"total": 2500, "cliente": "Axel Hernandez"}
    assert fake_repo.total_acumulado() == 4000
    fake_repo.limpiar()
    assert fake_repo.pedidos == []


@pytest.mark.parametrize("total", [0, -100])
def test_servicio_pedidos_valida_total(
    contenedor: Contenedor,
    fake_repo: FakeRepo,
    total: float,
) -> None:
    """Verifica que montos no positivos lancen ValueError sin guardar."""
    with contenedor.repo.override(providers.Object(fake_repo)):
        servicio = contenedor.servicio_pedidos()
        with pytest.raises(ValueError):
            servicio.registrar_pedido(total)

    assert fake_repo.pedidos == []


def test_servicio_pedidos_valida_cliente_vacio(
    contenedor: Contenedor,
    fake_repo: FakeRepo,
) -> None:
    """Verifica que un cliente en blanco lance ValueError."""
    with contenedor.repo.override(providers.Object(fake_repo)):
        servicio = contenedor.servicio_pedidos()
        with pytest.raises(ValueError, match="cliente no puede estar vacío"):
            servicio.registrar_pedido(500, cliente="   ")


def test_repo_real_lanza_runtime_error(contenedor: Contenedor) -> None:
    """Confirma que el repositorio real falla si no se sobreescribe."""
    with pytest.raises(RuntimeError, match="No usar el repositorio real"):
        contenedor.repo().guardar({"total": 9000})


if __name__ == "__main__":
    raise SystemExit(pytest.main([__file__, "-v"]))
