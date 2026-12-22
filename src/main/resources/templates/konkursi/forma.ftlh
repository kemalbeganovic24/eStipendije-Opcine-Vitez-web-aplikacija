<#-- Ista forma za novi konkurs (POST) i izmjenu (PUT). -->
<#import "../dijelovi/okvir.ftlh" as o>
<#assign naslov = id???then("Uredi konkurs", "Novi konkurs")>
<@o.stranica naslov=naslov>
<h1>${naslov}</h1>
<@o.greskaForme/>
<form class="kartica forma" method="post" action="/konkursi<#if id??>/${id}?_method=PUT</#if>">
  <label class="siroko">Naziv konkursa <input name="naziv" value="${unos.naziv!}" maxlength="255" required></label>
  <label>Akademska godina <input name="akademskaGodina" value="${unos.akademskaGodina!}" placeholder="2026/2027" pattern="\d{4}/\d{4}" required></label>
  <label>Broj stipendija <input type="number" name="brojStipendija" value="${unos.brojStipendija!}" min="1" required></label>
  <label>Ukupni budžet (KM) <input name="ukupanBudzet" value="${unos.ukupanBudzet!}" inputmode="decimal" required></label>
  <span></span>
  <label>Početak konkursa <input type="date" name="datumOd" value="${unos.datumOd!}" required></label>
  <label>Završetak konkursa <input type="date" name="datumDo" value="${unos.datumDo!}" required></label>
  <label>Rok za dopunu (neobavezno) <input type="date" name="rokDopune" value="${unos.rokDopune!}"></label>
  <label>Rok za žalbe (neobavezno) <input type="date" name="rokZalbi" value="${unos.rokZalbi!}"></label>
  <label class="siroko">Opis (neobavezno) <textarea name="opis" rows="4" maxlength="5000">${unos.opis!}</textarea></label>
  <div class="radnje siroko">
    <button class="dugme glavno">Sačuvaj</button>
    <a class="dugme" href="/konkursi<#if id??>/${id}</#if>">Odustani</a>
  </div>
</form>
</@o.stranica>
