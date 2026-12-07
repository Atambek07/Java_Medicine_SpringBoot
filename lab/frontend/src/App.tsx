import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { usePharmacy } from './hooks/usePharmacy.ts';
import { Header } from './components/Header';
import { PharmacyRail } from './components/PharmacyRail';
import { Overview } from './components/Overview';
import { MedicineTable } from './components/MedicineTable';
import { MedicineLabel } from './components/MedicineLabel';
import { MedicineForm } from './components/MedicineForm';
import { PharmacyForm } from './components/PharmacyForm';
import { SellDialog } from './components/SellDialog';
import { ConfirmDialog } from './components/ConfirmDialog';
import { CommandPalette, type Command } from './components/CommandPalette';
import { toast } from './components/ToastStack';
import { formatInt, LOW_STOCK, plural } from './utils/format.ts';
import type { MedicineDetails, Pharmacy } from './types.ts';

type Confirm =
  | { kind: 'medicine'; item: MedicineDetails }
  | { kind: 'pharmacy'; item: Pharmacy };

/** Выгрузка текущей таблицы в CSV (Excel открывает UTF-8 с BOM). */
function downloadCsv(rows: MedicineDetails[]) {
  const head = ['id', 'Название', 'Производитель', 'Цена', 'Упаковок', 'На сумму', 'Аптека'];
  const esc = (v: string | number) => `"${String(v).replace(/"/g, '""')}"`;
  const lines = rows.map((m) =>
    [m.id, m.name, m.manufacturer, m.price, m.quantity, m.totalValue, m.pharmacy].map(esc).join(';'),
  );
  const blob = new Blob(['﻿' + [head.map(esc).join(';'), ...lines].join('\r\n')], {
    type: 'text/csv;charset=utf-8',
  });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = `склад-${new Date().toISOString().slice(0, 10)}.csv`;
  a.click();
  URL.revokeObjectURL(a.href);
}

function readHash(): number | null {
  const m = /^#m(\d+)$/.exec(location.hash);
  return m ? Number(m[1]) : null;
}

function isTyping(target: EventTarget | null): boolean {
  const el = target as HTMLElement | null;
  return !!el && (el.isContentEditable || ['INPUT', 'TEXTAREA', 'SELECT'].includes(el.tagName));
}

export default function App() {
  const store = usePharmacy();
  const { visible, medicines, pharmacies, filters, setFilters } = store;

  // Выбранное лекарство живёт в адресе (#m4): ссылкой на карточку можно поделиться.
  const [selectedId, setSelectedId] = useState<number | null>(readHash);
  useEffect(() => {
    const hash = selectedId === null ? '' : `#m${selectedId}`;
    if (location.hash !== hash) history.replaceState(null, '', location.pathname + location.search + hash);
  }, [selectedId]);
  const [form, setForm] = useState<{ open: boolean; medicine: MedicineDetails | null }>({ open: false, medicine: null });
  const [pharmacyFormOpen, setPharmacyFormOpen] = useState(false);
  const [selling, setSelling] = useState<MedicineDetails | null>(null);
  const [confirm, setConfirm] = useState<Confirm | null>(null);
  const [paletteOpen, setPaletteOpen] = useState(false);
  const searchRef = useRef<HTMLInputElement>(null);

  const selected = medicines.find((m) => m.id === selectedId) ?? null;
  const low = medicines.filter((m) => m.quantity < LOW_STOCK).length;
  const anyDialog = form.open || pharmacyFormOpen || selling !== null || confirm !== null || paletteOpen;

  // Выбранное лекарство удалено — снять выбор.
  useEffect(() => {
    if (selectedId !== null && medicines.length > 0 && !selected) setSelectedId(null);
  }, [medicines, selected, selectedId]);

  const openCreate = useCallback(() => setForm({ open: true, medicine: null }), []);
  const openEdit = useCallback((m: MedicineDetails) => setForm({ open: true, medicine: m }), []);

  /** Перейти по строкам таблицы в том порядке, в котором они видны (с учётом сортировки). */
  const step = useCallback(
    (dir: 1 | -1) => {
      const ids = [...document.querySelectorAll<HTMLTableRowElement>('tr[data-id]')].map((r) => Number(r.dataset.id));
      if (ids.length === 0) return;
      const i = selectedId === null ? -1 : ids.indexOf(selectedId);
      const next = ids[Math.min(Math.max(i + dir, 0), ids.length - 1)];
      setSelectedId(next);
      document.querySelector(`tr[data-id="${next}"]`)?.scrollIntoView({ block: 'nearest' });
    },
    [selectedId],
  );

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault();
        setPaletteOpen((o) => !o);
        return;
      }
      if (anyDialog || isTyping(e.target) || e.ctrlKey || e.metaKey || e.altKey) return;
      const key = e.key.toLowerCase();
      const actions: Record<string, () => void> = {
        '/': () => searchRef.current?.focus(),
        n: openCreate,
        т: openCreate,
        p: () => setPharmacyFormOpen(true),
        з: () => setPharmacyFormOpen(true),
        r: () => void store.reload(),
        к: () => void store.reload(),
        j: () => step(1),
        о: () => step(1),
        arrowdown: () => step(1),
        k: () => step(-1),
        л: () => step(-1),
        arrowup: () => step(-1),
        escape: () => setSelectedId(null),
      };
      if (selected) {
        const sell = () => selected.quantity > 0 && setSelling(selected);
        Object.assign(actions, {
          s: sell,
          ы: sell,
          e: () => openEdit(selected),
          у: () => openEdit(selected),
          delete: () => setConfirm({ kind: 'medicine', item: selected }),
        });
      }
      const action = actions[key];
      if (action) {
        e.preventDefault();
        action();
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [anyDialog, openCreate, openEdit, selected, step, store]);

  const commands = useMemo<Command[]>(() => {
    const list: Command[] = [
      { id: 'new-med', group: 'Действие', title: 'Добавить лекарство', hint: 'N', run: openCreate },
      { id: 'new-ph', group: 'Действие', title: 'Добавить аптеку', hint: 'P', run: () => setPharmacyFormOpen(true) },
      { id: 'reload', group: 'Действие', title: 'Обновить данные', hint: 'R', run: () => void store.reload() },
      { id: 'csv', group: 'Действие', title: 'Выгрузить таблицу в CSV', run: () => downloadCsv(visible) },
      { id: 'low', group: 'Действие', title: 'Показать, что заканчивается', run: () => {
          const first = [...medicines].sort((a, b) => a.quantity - b.quantity)[0];
          if (first) setSelectedId(first.id);
        } },
      { id: 'all', group: 'Аптека', title: 'Вся сеть', run: () => setFilters((f) => ({ ...f, pharmacyId: null })) },
    ];
    for (const p of pharmacies) {
      list.push({ id: `ph-${p.id}`, group: 'Аптека', title: p.name, hint: p.address,
        run: () => setFilters((f) => ({ ...f, pharmacyId: p.id })) });
    }
    for (const m of medicines) {
      list.push({ id: `open-${m.id}`, group: 'Открыть', title: m.name, hint: m.pharmacy, run: () => setSelectedId(m.id) });
      if (m.quantity > 0) {
        list.push({ id: `sell-${m.id}`, group: 'Продать', title: m.name, hint: `${formatInt(m.quantity)} уп.`, run: () => setSelling(m) });
      }
    }
    return list;
  }, [medicines, openCreate, pharmacies, setFilters, store, visible]);

  const filtered = filters.manufacturer.trim() !== '' || filters.pharmacyId !== null;
  const firstLoad = store.loading && medicines.length === 0;

  return (
    <div className={`app ${selected ? 'has-label' : ''}`}>
      <Header
        online={store.error === null && store.updatedAt !== null}
        updatedAt={store.updatedAt}
        onRefresh={() => void store.reload()}
        onPalette={() => setPaletteOpen(true)}
      />

      <PharmacyRail
        pharmacies={pharmacies}
        perPharmacy={store.medicinesPerPharmacy}
        total={medicines.length}
        selected={filters.pharmacyId}
        onSelect={(id) => setFilters((f) => ({ ...f, pharmacyId: id }))}
        onAdd={() => setPharmacyFormOpen(true)}
        onDelete={(p) => setConfirm({ kind: 'pharmacy', item: p })}
      />

      <main className="main">
        <Overview stockValue={store.stockValue} count={store.count} packs={store.totalPacks} low={low} />

        <div className="toolbar">
          <label className="search">
            <span className="sr-only">Поиск по производителю</span>
            <input
              ref={searchRef}
              type="search"
              placeholder="Производитель, например «Фармак»"
              value={filters.manufacturer}
              onChange={(e) => setFilters((f) => ({ ...f, manufacturer: e.target.value }))}
              onKeyDown={(e) => e.key === 'Escape' && (e.currentTarget.blur())}
            />
            <kbd aria-hidden="true">/</kbd>
          </label>
          <p className="toolbar__count" aria-live="polite">
            {filtered ? `Показано ${formatInt(visible.length)} из ${formatInt(medicines.length)}` : plural(medicines.length, 'позиция', 'позиции', 'позиций')}
          </p>
          <button type="button" className="btn btn--ghost" onClick={() => downloadCsv(visible)} disabled={visible.length === 0}>
            CSV
          </button>
          <button type="button" className="btn btn--primary" onClick={openCreate} disabled={pharmacies.length === 0}>
            + Лекарство <kbd>N</kbd>
          </button>
        </div>

        {store.error && (
          <div className="banner" role="alert">
            <p>{store.error}</p>
            <button type="button" className="btn btn--small" onClick={() => void store.reload()}>
              Повторить
            </button>
          </div>
        )}

        <div className="table-wrap">
          {firstLoad ? (
            <div className="skeleton" aria-busy="true" aria-label="Загрузка">
              {Array.from({ length: 5 }, (_, i) => <span key={i} />)}
            </div>
          ) : visible.length === 0 ? (
            <div className="empty">
              {filtered ? (
                <>
                  <p>Под фильтр ничего не попало.</p>
                  <button type="button" className="btn btn--ghost" onClick={() => setFilters({ manufacturer: '', pharmacyId: null })}>
                    Сбросить фильтры
                  </button>
                </>
              ) : (
                <>
                  <p>На складе пока пусто.</p>
                  <button type="button" className="btn btn--primary" onClick={openCreate}>
                    Добавить первое лекарство
                  </button>
                </>
              )}
            </div>
          ) : (
            <MedicineTable medicines={visible} selectedId={selectedId} onSelect={setSelectedId} onSell={setSelling} />
          )}
        </div>
      </main>

      <MedicineLabel
        medicine={selected}
        onClose={() => setSelectedId(null)}
        onSell={() => selected && setSelling(selected)}
        onEdit={() => selected && openEdit(selected)}
        onDelete={() => selected && setConfirm({ kind: 'medicine', item: selected })}
      />

      <MedicineForm
        open={form.open}
        medicine={form.medicine}
        pharmacies={pharmacies}
        defaultPharmacyId={filters.pharmacyId}
        onClose={() => setForm({ open: false, medicine: null })}
        onSave={async (body) => {
          if (form.medicine) {
            await store.updateMedicine(form.medicine.id, body);
            toast(`Изменения сохранены: ${body.name}`, 'success');
          } else {
            const created = await store.createMedicine(body);
            setSelectedId(created.id);
            toast(`Добавлено: ${created.name}`, 'success');
          }
        }}
      />
      <PharmacyForm
        open={pharmacyFormOpen}
        onClose={() => setPharmacyFormOpen(false)}
        onSave={async (body) => {
          const created = await store.createPharmacy(body);
          setFilters((f) => ({ ...f, pharmacyId: created.id }));
          toast(`Аптека добавлена: ${created.name}`, 'success');
        }}
      />
      <SellDialog
        medicine={selling}
        onClose={() => setSelling(null)}
        onSell={async (n) => {
          if (!selling) return;
          const after = await store.sell(selling.id, n);
          toast(`Продано ${formatInt(n)} уп.: ${after.name}, осталось ${formatInt(after.quantity)}`, 'success');
        }}
      />
      <ConfirmDialog
        open={confirm !== null}
        title={confirm?.kind === 'pharmacy' ? 'Удалить аптеку?' : 'Удалить лекарство?'}
        text={
          confirm?.kind === 'pharmacy'
            ? `Аптека «${confirm.item.name}» исчезнет из списка. Сервер не удалит аптеку, пока в ней есть лекарства.`
            : `«${confirm?.item.name ?? ''}» будет удалено со склада. Вернуть его можно только добавив заново.`
        }
        action="Удалить"
        onClose={() => setConfirm(null)}
        onConfirm={async () => {
          if (!confirm) return;
          if (confirm.kind === 'pharmacy') {
            await store.removePharmacy(confirm.item.id);
            if (filters.pharmacyId === confirm.item.id) setFilters((f) => ({ ...f, pharmacyId: null }));
          } else {
            await store.removeMedicine(confirm.item.id);
          }
          toast(`Удалено: ${confirm.item.name}`, 'success');
        }}
      />
      <CommandPalette open={paletteOpen} commands={commands} onClose={() => setPaletteOpen(false)} />
    </div>
  );
}
